package com.example.kira.notificationservice.data.db.model;

import com.example.kira.notificationservice.data.db.enums.Channel;
import com.example.kira.notificationservice.data.db.enums.EventType;
import com.example.kira.notificationservice.data.db.enums.NotificationStatus;
import com.example.kira.notificationservice.data.db.enums.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@EqualsAndHashCode(callSuper = true)
@Document(collection = "notifications")
@CompoundIndex(def = "{'sourceEventId': 1, 'eventType': 1}", unique = true)
public class Notification extends BaseDocument {
    
    @NotNull
    private EventType eventType;
    
    @Indexed
    @NotBlank
    private String recipientId;
    
    @Indexed
    @NotNull
    private Role resolvedRole;
    
    @NotEmpty
    private List<Channel> channels;
    
    private Map<String, Object> payload;
    
    private NotificationStatus status = NotificationStatus.PENDING;
    
    private UUID sourceEventId;
    
    private String lastError;
    
    private Instant sentAt;
}