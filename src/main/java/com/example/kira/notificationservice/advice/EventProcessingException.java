package com.example.kira.notificationservice.advice;

import java.util.UUID;

public class EventProcessingException extends NotificationException {
    private final UUID eventId;
    
    public EventProcessingException(UUID eventId, String message) {
        super(message);
        this.eventId = eventId;
    }
    
    public EventProcessingException(UUID eventId, String message, Throwable cause) {
        super(message, cause);
        this.eventId = eventId;
    }
    
    public UUID getEventId() {
        return eventId;
    }
}