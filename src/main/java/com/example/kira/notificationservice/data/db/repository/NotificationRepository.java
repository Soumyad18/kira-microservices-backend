package com.example.kira.notificationservice.data.db.repository;

import com.example.kira.notificationservice.data.db.enums.NotificationStatus;
import com.example.kira.notificationservice.data.db.enums.Role;
import com.example.kira.notificationservice.data.db.model.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface NotificationRepository extends MongoRepository<Notification, UUID> {
    
    Page<Notification> findByRecipientIdAndResolvedRole(String recipientId, Role role, Pageable pageable);
    
    Page<Notification> findByRecipientIdAndResolvedRoleAndStatus(String recipientId, Role role, NotificationStatus status, Pageable pageable);
    
    Page<Notification> findByRecipientIdAndResolvedRoleAndCreatedAtBetween(String recipientId, Role role, Instant from, Instant to, Pageable pageable);
    
    List<Notification> findByStatus(NotificationStatus status);
    
    boolean existsBySourceEventId(UUID sourceEventId);
}