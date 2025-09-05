package com.example.kira.paymentservice.data.kafka.listener;

import com.example.kira.paymentservice.data.dto.CustomerDto;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class CustomerKafkaListener {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public CustomerKafkaListener(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(topics = "customer-request-topic", groupId = "customer-service")
    public void consumeCustomerRequest(ConsumerRecord<String, String> record) {
        String correlationId = record.key();
        String customerId = record.value();

        System.out.println("Received customer request: " + customerId);

        // 🔹 Fetch from DB (dummy response for now)
        CustomerDto customerDto = new CustomerDto(customerId, "John Doe", "john@example.com");

        // Send back response
        kafkaTemplate.send("customer-response-topic", correlationId, customerDto);
    }
}