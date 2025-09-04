package com.example.kira.notificationservice.service;

import com.example.kira.notificationservice.data.dto.EventEnvelope;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class DlqService {
    
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final MetricsService metricsService;
    
    public void sendToDlq(String originalTopic, EventEnvelope event, Exception exception) {
        try {
            String dlqTopic = originalTopic + ".DLT";
            
            // Enrich event with DLQ metadata
            Map<String, Object> dlqPayload = Map.of(
                "originalEvent", event,
                "failureReason", exception.getMessage(),
                "failureTimestamp", Instant.now(),
                "originalTopic", originalTopic,
                "exceptionClass", exception.getClass().getSimpleName()
            );
            
            kafkaTemplate.send(dlqTopic, event.getEventId().toString(), dlqPayload);
            
            metricsService.incrementDlqMessage(originalTopic);
            log.error("Event {} sent to DLQ topic {} due to: {}", 
                     event.getEventId(), dlqTopic, exception.getMessage());
            
        } catch (Exception e) {
            log.error("Failed to send event {} to DLQ", event.getEventId(), e);
            metricsService.incrementDlqFailure(originalTopic);
        }
    }
    
    public void sendNotificationToDlq(String notificationId, String reason) {
        try {
            String dlqTopic = "notification.failures.DLT";
            
            Map<String, Object> dlqPayload = Map.of(
                "notificationId", notificationId,
                "failureReason", reason,
                "failureTimestamp", Instant.now(),
                "type", "NOTIFICATION_FAILURE"
            );
            
            kafkaTemplate.send(dlqTopic, notificationId, dlqPayload);
            
            metricsService.incrementDlqMessage("notification.failures");
            log.error("Notification {} sent to DLQ due to: {}", notificationId, reason);
            
        } catch (Exception e) {
            log.error("Failed to send notification {} to DLQ", notificationId, e);
            metricsService.incrementDlqFailure("notification.failures");
        }
    }
}