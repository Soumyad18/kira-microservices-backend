package com.example.kira.notificationservice.data.dao.impl;

import com.example.kira.notificationservice.data.dao.NotificationDao;
import com.example.kira.notificationservice.data.db.enums.NotificationStatus;
import com.example.kira.notificationservice.data.db.enums.Role;
import com.example.kira.notificationservice.data.db.model.Notification;
import com.example.kira.notificationservice.data.db.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class NotificationDaoImpl implements NotificationDao {
    
    private final NotificationRepository repository;
    
    @Override
    public Notification save(Notification notification) {
        return repository.save(notification);
    }
    
    @Override
    public Optional<Notification> findById(UUID id) {
        return repository.findById(id);
    }
    
    @Override
    public Page<Notification> findByRecipient(String recipientId, Role role, Pageable pageable) {
        return repository.findByRecipientIdAndResolvedRole(recipientId, role, pageable);
    }
    
    @Override
    public Page<Notification> findByRecipientAndStatus(String recipientId, Role role, NotificationStatus status, Pageable pageable) {
        return repository.findByRecipientIdAndResolvedRoleAndStatus(recipientId, role, status, pageable);
    }
    
    @Override
    public Page<Notification> findByRecipientAndDateRange(String recipientId, Role role, Instant from, Instant to, Pageable pageable) {
        return repository.findByRecipientIdAndResolvedRoleAndCreatedAtBetween(recipientId, role, from, to, pageable);
    }
    
    @Override
    public List<Notification> findByStatus(NotificationStatus status) {
        return repository.findByStatus(status);
    }
    
    @Override
    public boolean existsBySourceEventId(UUID sourceEventId) {
        return repository.existsBySourceEventId(sourceEventId);
    }
}