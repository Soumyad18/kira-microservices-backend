package com.example.kira.notificationservice.kafka;

import com.example.kira.notificationservice.service.MetricsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class DlqConsumer {
    
    private final MetricsService metricsService;
    private final ObjectMapper objectMapper;
    
    @KafkaListener(topics = {
        "customer.events.DLT", 
        "order.events.DLT", 
        "payment.events.DLT", 
        "product.events.DLT", 
        "system.events.DLT",
        "notification.failures.DLT"
    })
    public void handleDlqMessage(@Payload Map<String, Object> dlqMessage,
                                @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                                @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                                @Header(KafkaHeaders.OFFSET) long offset,
                                Acknowledgment acknowledgment) {
        try {
            log.error("Processing DLQ message from topic {} partition {} offset {}: {}", 
                     topic, partition, offset, objectMapper.writeValueAsString(dlqMessage));
            
            // Extract failure information
            String failureReason = (String) dlqMessage.get("failureReason");
            String originalTopic = (String) dlqMessage.get("originalTopic");
            String exceptionClass = (String) dlqMessage.get("exceptionClass");
            
            // Log detailed failure information
            log.error("DLQ Message Details - Original Topic: {}, Failure: {}, Exception: {}", 
                     originalTopic, failureReason, exceptionClass);
            
            // Update metrics
            metricsService.incrementDlqProcessed(originalTopic != null ? originalTopic : topic);
            
            // Here you could implement:
            // 1. Store in database for manual review
            // 2. Send alerts to monitoring systems
            // 3. Attempt alternative processing
            // 4. Forward to external systems for analysis
            
            acknowledgment.acknowledge();
            
        } catch (Exception e) {
            log.error("Failed to process DLQ message from topic {}", topic, e);
            // Don't acknowledge - message will be retried or go to another DLQ level
        }
    }
    
    @KafkaListener(topics = "notification.manual.retry")
    public void handleManualRetry(@Payload Map<String, Object> retryMessage,
                                 @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                                 Acknowledgment acknowledgment) {
        try {
            log.info("Processing manual retry message from topic {}: {}", 
                    topic, objectMapper.writeValueAsString(retryMessage));
            
            // Extract original event and attempt reprocessing
            // This would integrate with your notification service
            
            acknowledgment.acknowledge();
            
        } catch (Exception e) {
            log.error("Failed to process manual retry message from topic {}", topic, e);
        }
    }
}