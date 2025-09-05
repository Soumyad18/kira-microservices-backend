package com.example.kira.notificationservice.kafka;

import com.example.kira.notificationservice.data.db.enums.EventType;
import com.example.kira.notificationservice.data.dto.EventEnvelope;
import com.example.kira.notificationservice.service.DlqService;
import com.example.kira.notificationservice.service.MetricsService;
import com.example.kira.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class EventConsumer {
    
    private final NotificationService notificationService;
    private final MetricsService metricsService;
    private final DlqService dlqService;
    
    @KafkaListener(topics = {"customer.events", "order.events", "payment.events", "product.events", "system.events"})
    public void handleEvent(@Payload EventEnvelope event, 
                           @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                           @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                           @Header(KafkaHeaders.OFFSET) long offset,
                           Acknowledgment acknowledgment) {
        try {
            log.info("Processing event {} from topic {} partition {} offset {}", 
                    event.getEventId(), topic, partition, offset);
            
            notificationService.processEvent(event);
            metricsService.incrementEventProcessed(EventType.fromValue(event.getEventType()));
            acknowledgment.acknowledge();
            
            log.info("Successfully processed event {}", event.getEventId());
        } catch (Exception e) {
            log.error("Failed to process event {} from topic {}", event.getEventId(), topic, e);
            
            // For certain exceptions, send directly to DLQ without retries
            if (isNonRetryableException(e)) {
                dlqService.sendToDlq(topic, event, e);
                acknowledgment.acknowledge(); // Acknowledge to prevent further retries
            }
            // For retryable exceptions, don't acknowledge - let Kafka error handler manage retries
        }
    }
    
    private boolean isNonRetryableException(Exception e) {
        return e instanceof IllegalArgumentException ||
               e instanceof com.fasterxml.jackson.core.JsonProcessingException ||
               e instanceof org.springframework.messaging.converter.MessageConversionException;
    }
}