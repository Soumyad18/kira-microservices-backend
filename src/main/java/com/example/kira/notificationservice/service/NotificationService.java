package com.example.kira.notificationservice.service;

import com.example.kira.notificationservice.data.db.enums.Channel;
import com.example.kira.notificationservice.data.db.enums.NotificationStatus;
import com.example.kira.notificationservice.data.db.enums.Role;
import com.example.kira.notificationservice.data.db.model.Notification;
import com.example.kira.notificationservice.data.dto.EventEnvelope;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface NotificationService {
    
    void processEvent(EventEnvelope event);
    
    void sendDirectNotification(String eventType, String recipientId, Role role, List<Channel> channels, Map<String, Object> payload);
    
    Page<Notification> getNotifications(String recipientId, Role role, Pageable pageable);
    
    Page<Notification> getNotificationsByStatus(String recipientId, Role role, NotificationStatus status, Pageable pageable);
    
    Page<Notification> getNotificationsByDateRange(String recipientId, Role role, Instant from, Instant to, Pageable pageable);
    
    Optional<Notification> getNotificationById(UUID id);
    
    void resendNotification(UUID notificationId);
}