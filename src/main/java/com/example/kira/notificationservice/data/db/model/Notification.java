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
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@EqualsAndHashCode(callSuper = true)
@Document(collection = "notifications")
@CompoundIndex(def = "{'source_event_id': 1, 'event_type': 1}", unique = true)
@CompoundIndex(def = "{'recipient_id': 1, 'status': 1, 'created_at': -1}")
@CompoundIndex(def = "{'event_type': 1, 'status': 1, 'created_at': -1}")
public class Notification extends BaseDocument {
    
    @NotNull
    @Field("event_type")
    @Indexed
    private EventType eventType;
    
    @Indexed
    @NotBlank
    @Field("recipient_id")
    private String recipientId;
    
    @Indexed
    @NotNull
    @Field("resolved_role")
    private Role resolvedRole;
    
    @NotEmpty
    @Field("channels")
    private List<Channel> channels;
    
    @Field("payload")
    private Map<String, Object> payload;
    
    @Field("status")
    @Indexed
    private NotificationStatus status = NotificationStatus.PENDING;
    
    @Field("source_event_id")
    @Indexed
    private UUID sourceEventId;
    
    @Field("last_error")
    private String lastError;
    
    @Field("sent_at")
    private Instant sentAt;
}