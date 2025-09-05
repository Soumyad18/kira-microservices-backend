package com.example.kira.paymentservice.data.kafka.listener;

import com.example.kira.paymentservice.data.dto.ProductItemDto;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class ProductKafkaListener {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public ProductKafkaListener(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(topics = "product-request-topic", groupId = "product-service")
    public void consumeProductRequest(ConsumerRecord<String, String> record) {
        String correlationId = record.key();
        String[] parts = record.value().split(":");
        String orderId = parts[0];
        String status = parts.length > 1 ? parts[1] : "PENDING";

        System.out.println("Received product request for orderId=" + orderId + ", status=" + status);

        // 🔹 Fetch from DB (dummy response for now)
        List<ProductItemDto> products = Arrays.asList(
                new ProductItemDto("P01", "Laptop", 2, 50000.0),
                new ProductItemDto("P02", "Mouse", 1, 1000.0)
        );

        // Send back response
        kafkaTemplate.send("product-response-topic", correlationId, products);
    }
}
