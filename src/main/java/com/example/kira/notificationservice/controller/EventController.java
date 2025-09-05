package com.example.kira.notificationservice.controller;

import com.example.kira.notificationservice.data.dto.EventEnvelope;
import com.example.kira.notificationservice.data.dto.response.EventPublishResponse;
import com.example.kira.notificationservice.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
@Tag(name = "Events", description = "Event publishing and processing operations")
public class EventController {
    
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final NotificationService notificationService;
    
    @Operation(
        summary = "Publish Event",
        description = "Publish an event to the notification system for asynchronous processing"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "202", description = "Event published successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid event data")
    })
    @PostMapping("/publish")
    public ResponseEntity<EventPublishResponse> publishEvent(
        @Parameter(description = "Event data to publish", required = true)
        @Valid @RequestBody EventEnvelope event) {
        try {
            String topic = getTopicForEvent(event.getEventType());
            kafkaTemplate.send(topic, event.getEventId().toString(), event);
            
            log.info("Event {} published to topic {}", event.getEventId(), topic);
            return ResponseEntity.accepted().body(EventPublishResponse.published(event.getEventId()));
        } catch (Exception e) {
            log.error("Failed to publish event {}", event.getEventId(), e);
            return ResponseEntity.badRequest().body(EventPublishResponse.rejected(event.getEventId()));
        }
    }
    
    @Operation(
        summary = "Process Event Directly",
        description = "Process an event synchronously without going through Kafka"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Event processed successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid event data"),
        @ApiResponse(responseCode = "500", description = "Processing failed")
    })
    @PostMapping("/process")
    public ResponseEntity<Void> processEventDirect(
        @Parameter(description = "Event data to process", required = true)
        @Valid @RequestBody EventEnvelope event) {
        try {
            notificationService.processEvent(event);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("Failed to process event directly {}", event.getEventId(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    private String getTopicForEvent(String eventType) {
        if (eventType.startsWith("customer.")) return "customer.events";
        if (eventType.startsWith("order.")) return "order.events";
        if (eventType.startsWith("payment.")) return "payment.events";
        if (eventType.startsWith("product.")) return "product.events";
        if (eventType.startsWith("system.")) return "system.events";
        return "notification.events";
    }
}