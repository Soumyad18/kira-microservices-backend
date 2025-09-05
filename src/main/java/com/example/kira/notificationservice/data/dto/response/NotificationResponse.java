package com.example.kira.notificationservice.data.dto.response;

import com.example.kira.notificationservice.data.db.enums.Channel;
import com.example.kira.notificationservice.data.db.enums.EventType;
import com.example.kira.notificationservice.data.db.enums.NotificationStatus;
import com.example.kira.notificationservice.data.db.enums.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Schema(description = "Notification details response")
public class NotificationResponse {
    @Schema(description = "Unique notification identifier", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID id;
    @Schema(description = "Event type that triggered this notification")
    private EventType eventType;
    @Schema(description = "Recipient identifier", example = "customer123")
    private String recipientId;
    @Schema(description = "Resolved recipient role")
    private Role resolvedRole;
    @Schema(description = "Notification channels used")
    private List<Channel> channels;
    @Schema(description = "Notification payload data")
    private Map<String, Object> payload;
    @Schema(description = "Current notification status")
    private NotificationStatus status;
    @Schema(description = "Last error message if failed", example = "SMTP connection timeout")
    private String lastError;
    @Schema(description = "When notification was created", example = "2024-01-01T12:00:00Z")
    private Instant createdAt;
    @Schema(description = "When notification was sent", example = "2024-01-01T12:01:00Z")
    private Instant sentAt;
}