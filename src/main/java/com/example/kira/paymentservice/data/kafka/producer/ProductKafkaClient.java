package com.example.kira.paymentservice.data.kafka.producer;

import com.example.kira.paymentservice.data.dto.ProductItemDto;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ProductKafkaClient {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ConcurrentHashMap<String, CompletableFuture<List<ProductItemDto>>> pendingRequests = new ConcurrentHashMap<>();

    public ProductKafkaClient(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public ResponseEntity<List<ProductItemDto>> getProductDetails(String orderId, String status) {
        String correlationId = UUID.randomUUID().toString();
        CompletableFuture<List<ProductItemDto>> future = new CompletableFuture<>();
        pendingRequests.put(correlationId, future);

        // Send request
        kafkaTemplate.send("product-request-topic", correlationId, orderId + ":" + status);

        try {
            List<ProductItemDto> response = future.get(); // block until response arrives
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get product details via Kafka", e);
        }
    }

    @KafkaListener(topics = "product-response-topic", groupId = "payment-service")
    public void consumeResponse(ConsumerRecord<String, List<ProductItemDto>> record) {
        String correlationId = record.key();
        List<ProductItemDto> response = record.value();

        CompletableFuture<List<ProductItemDto>> future = pendingRequests.remove(correlationId);
        if (future != null) {
            future.complete(response);
        }
    }
}
