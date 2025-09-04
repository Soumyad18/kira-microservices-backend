package com.example.kira.notificationservice.data.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class EventPublishResponse {
    private UUID eventId;
    private String status;
    
    public static EventPublishResponse published(UUID eventId) {
        return new EventPublishResponse(eventId, "PUBLISHED");
    }
    
    public static EventPublishResponse rejected(UUID eventId) {
        return new EventPublishResponse(eventId, "REJECTED");
    }
}