package com.example.kira.paymentservice.data.kafka.producer;

import com.example.kira.paymentservice.data.dto.CustomerDto;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class CustomerKafkaClient {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ConcurrentHashMap<String, CompletableFuture<CustomerDto>> pendingRequests = new ConcurrentHashMap<>();

    public CustomerKafkaClient(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public ResponseEntity<CustomerDto> customerInfo(String customerId) {
        String correlationId = UUID.randomUUID().toString();
        CompletableFuture<CustomerDto> future = new CompletableFuture<>();
        pendingRequests.put(correlationId, future);

        // Send request
        kafkaTemplate.send("customer-request-topic", correlationId, customerId);

        try {
            CustomerDto response = future.get(); // block until response arrives
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get customer info via Kafka", e);
        }
    }

    @KafkaListener(topics = "customer-response-topic", groupId = "payment-service")
    public void consumeResponse(ConsumerRecord<String, CustomerDto> record) {
        String correlationId = record.key();
        CustomerDto response = record.value();

        CompletableFuture<CustomerDto> future = pendingRequests.remove(correlationId);
        if (future != null) {
            future.complete(response);
        }
    }
}
