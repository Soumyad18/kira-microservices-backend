package com.example.kira.notificationservice.data.dao;

import com.example.kira.notificationservice.data.db.enums.NotificationStatus;
import com.example.kira.notificationservice.data.db.enums.Role;
import com.example.kira.notificationservice.data.db.model.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationDao {
    
    Notification save(Notification notification);
    
    Optional<Notification> findById(UUID id);
    
    Page<Notification> findByRecipient(String recipientId, Role role, Pageable pageable);
    
    Page<Notification> findByRecipientAndStatus(String recipientId, Role role, NotificationStatus status, Pageable pageable);
    
    Page<Notification> findByRecipientAndDateRange(String recipientId, Role role, Instant from, Instant to, Pageable pageable);
    
    List<Notification> findByStatus(NotificationStatus status);
    
    boolean existsBySourceEventId(UUID sourceEventId);
}