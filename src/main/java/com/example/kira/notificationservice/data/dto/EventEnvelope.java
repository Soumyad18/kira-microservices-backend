package com.example.kira.notificationservice.data.dto;

import com.example.kira.notificationservice.data.dto.validation.ValidEventType;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Data
@Schema(description = "Event envelope containing event metadata and payload")
public class EventEnvelope {
    
    @Schema(description = "Unique identifier for the event", example = "123e4567-e89b-12d3-a456-426614174000")
    @NotNull
    private UUID eventId;
    
    @Schema(description = "Type of the event", example = "customer.registration")
    @NotBlank
    @ValidEventType
    private String eventType;
    
    @Schema(description = "When the event occurred", example = "2024-01-01T12:00:00Z")
    @NotNull
    private Instant occurredAt;
    
    @Schema(description = "Service that generated the event", example = "customer-service")
    @NotBlank
    private String sourceService;
    
    @Schema(description = "Event payload containing relevant data", example = "{\"customerId\": \"123\", \"email\": \"customer@example.com\"}")
    @NotNull
    private Map<String, Object> payload;
    
    @Schema(description = "Event metadata for tracing and correlation")
    private EventMeta meta;
    
    @Data
    @Schema(description = "Event metadata")
    public static class EventMeta {
        @Schema(description = "Correlation ID for request tracking", example = "corr-123")
        private String correlationId;
        
        @Schema(description = "Trace ID for distributed tracing", example = "trace-456")
        private String traceId;
    }
}