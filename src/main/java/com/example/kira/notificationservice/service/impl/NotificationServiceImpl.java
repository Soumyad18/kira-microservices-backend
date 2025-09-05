package com.example.kira.notificationservice.service.impl;

import com.example.kira.notificationservice.advice.EventProcessingException;
import com.example.kira.notificationservice.data.dao.NotificationDao;
import com.example.kira.notificationservice.data.db.enums.Channel;
import com.example.kira.notificationservice.data.db.enums.EventType;
import com.example.kira.notificationservice.data.db.enums.NotificationStatus;
import com.example.kira.notificationservice.data.db.enums.Role;
import com.example.kira.notificationservice.data.db.model.Notification;
import com.example.kira.notificationservice.data.dto.EventEnvelope;
import com.example.kira.notificationservice.service.ContactResolutionService;
import com.example.kira.notificationservice.service.DlqService;
import com.example.kira.notificationservice.service.MetricsService;
import com.example.kira.notificationservice.service.NotificationMappingService;
import com.example.kira.notificationservice.service.NotificationService;
import com.example.kira.notificationservice.service.provider.ChannelProvider;
import com.example.kira.notificationservice.service.provider.EmailProvider;
import com.example.kira.notificationservice.service.provider.SmsProvider;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {
    
    private final NotificationDao notificationDao;
    private final NotificationMappingService mappingService;
    private final EmailProvider emailProvider;
    private final SmsProvider smsProvider;
    private final ContactResolutionService contactResolutionService;
    private final MetricsService metricsService;
    private final DlqService dlqService;
    
    @Value("${admin.default.recipient-id:admin}")
    private String defaultAdminRecipientId;
    
    @Override
    @Transactional
    public void processEvent(EventEnvelope event) {
        try {
            // Check for duplicate
            if (notificationDao.existsBySourceEventId(event.getEventId())) {
                log.info("Event {} already processed, skipping", event.getEventId());
                return;
            }
            
            EventType eventType = EventType.fromValue(event.getEventType());
            List<Role> recipients = mappingService.getRecipients(eventType);
            
            for (Role role : recipients) {
                String recipientId = extractRecipientId(event.getPayload(), role);
                if (recipientId != null && !recipientId.trim().isEmpty()) {
                    createAndSendNotification(event, eventType, recipientId, role);
                } else {
                    log.warn("No valid recipient ID found for role {} in event {}", role, event.getEventId());
                }
            }
        } catch (Exception e) {
            log.error("Failed to process event {}", event.getEventId(), e);
            throw new EventProcessingException(event.getEventId(), "Event processing failed: " + e.getMessage(), e);
        }
    }
    
    @Override
    public void sendDirectNotification(String eventType, String recipientId, Role role, List<Channel> channels, Map<String, Object> payload) {
        try {
            EventType type = EventType.fromValue(eventType);
            
            Notification notification = new Notification();
            notification.setEventType(type);
            notification.setRecipientId(recipientId);
            notification.setResolvedRole(role);
            notification.setChannels(channels);
            notification.setPayload(payload);
            notification.setStatus(NotificationStatus.PENDING);
            
            notification = notificationDao.save(notification);
            dispatchNotificationAsync(notification);
        } catch (Exception e) {
            log.error("Failed to send direct notification to {}", recipientId, e);
            throw e;
        }
    }
    
    @Override
    public Page<Notification> getNotifications(String recipientId, Role role, Pageable pageable) {
        return notificationDao.findByRecipient(recipientId, role, pageable);
    }
    
    @Override
    public Page<Notification> getNotificationsByStatus(String recipientId, Role role, NotificationStatus status, Pageable pageable) {
        return notificationDao.findByRecipientAndStatus(recipientId, role, status, pageable);
    }
    
    @Override
    public Page<Notification> getNotificationsByDateRange(String recipientId, Role role, Instant from, Instant to, Pageable pageable) {
        return notificationDao.findByRecipientAndDateRange(recipientId, role, from, to, pageable);
    }
    
    @Override
    public Optional<Notification> getNotificationById(UUID id) {
        return notificationDao.findById(id);
    }
    
    @Override
    public void resendNotification(UUID notificationId) {
        Optional<Notification> optNotification = notificationDao.findById(notificationId);
        if (optNotification.isPresent()) {
            Notification notification = optNotification.get();
            notification.setStatus(NotificationStatus.PENDING);
            notification.setLastError(null);
            notificationDao.save(notification);
            dispatchNotificationAsync(notification);
        }
    }
    
    private void createAndSendNotification(EventEnvelope event, EventType eventType, String recipientId, Role role) {
        List<Channel> channels = mappingService.getChannels(eventType, role);
        
        Notification notification = new Notification();
        notification.setEventType(eventType);
        notification.setRecipientId(recipientId);
        notification.setResolvedRole(role);
        notification.setChannels(channels);
        notification.setPayload(event.getPayload());
        notification.setStatus(NotificationStatus.PENDING);
        notification.setSourceEventId(event.getEventId());
        
        notification = notificationDao.save(notification);
        dispatchNotificationAsync(notification);
    }
    
    @Async("notificationExecutor")
    private void dispatchNotificationAsync(Notification notification) {
        Timer.Sample sample = metricsService.startNotificationTimer();
        boolean success = false;
        
        try {
            List<String> templates = mappingService.getTemplates(notification.getEventType(), notification.getResolvedRole());
            String templateId = templates.isEmpty() ? "DEFAULT" : templates.get(0);
            
            // Process channels in parallel for better performance
            List<CompletableFuture<Void>> channelTasks = notification.getChannels().stream()
                .map(channel -> CompletableFuture.runAsync(() -> {
                    try {
                        ChannelProvider provider = getChannelProvider(channel);
                        if (provider == null) {
                            log.error("No provider found for channel: {}", channel);
                            return;
                        }
                        
                        String recipient = contactResolutionService.resolveContact(
                            notification.getRecipientId(), 
                            notification.getResolvedRole(), 
                            channel
                        );
                        
                        if (recipient == null || recipient.trim().isEmpty()) {
                            log.error("No recipient resolved for {} via {}", notification.getRecipientId(), channel);
                            return;
                        }
                        
                        provider.send(recipient, templateId, notification.getPayload());
                        metricsService.incrementNotificationSent(channel, notification.getEventType());
                    } catch (Exception e) {
                        log.error("Failed to send notification via channel {}", channel, e);
                        metricsService.incrementNotificationFailed(channel, notification.getEventType());
                    }
                }))
                .collect(Collectors.toList());
            
            // Wait for all channel notifications to complete
            CompletableFuture.allOf(channelTasks.toArray(new CompletableFuture[0])).join();
            
            notification.setStatus(NotificationStatus.SENT);
            notification.setSentAt(Instant.now());
            success = true;
            
        } catch (Exception e) {
            notification.setStatus(NotificationStatus.FAILED);
            notification.setLastError(e.getMessage());
            
            for (Channel channel : notification.getChannels()) {
                metricsService.incrementNotificationFailed(channel, notification.getEventType());
            }
            
            // Send to DLQ if all retries exhausted or critical failure
            if (isCriticalFailure(e)) {
                dlqService.sendNotificationToDlq(notification.getId().toString(), e.getMessage());
            }
            
            log.error("Failed to dispatch notification {}", notification.getId(), e);
        } finally {
            // Always record timing and save notification
            try {
                if (success) {
                    for (Channel channel : notification.getChannels()) {
                        metricsService.recordNotificationTime(sample, channel);
                    }
                } else {
                    // Record failed notification timing
                    sample.stop(Timer.builder("notification.failed.time")
                        .register(metricsService.getMeterRegistry()));
                }
            } catch (Exception e) {
                log.warn("Failed to record metrics timing", e);
            }
            notificationDao.save(notification);
        }
    }
    
    private ChannelProvider getChannelProvider(Channel channel) {
        return switch (channel) {
            case EMAIL -> emailProvider;
            case SMS -> smsProvider;
        };
    }
    
    private String extractRecipientId(Map<String, Object> payload, Role role) {
        if (payload == null) {
            return role == Role.ADMIN ? defaultAdminRecipientId : null;
        }
        
        return switch (role) {
            case CUSTOMER -> {
                Object customerId = payload.get("customerId");
                yield customerId != null ? customerId.toString() : null;
            }
            case VENDOR -> {
                Object vendorId = payload.get("vendorId");
                yield vendorId != null ? vendorId.toString() : null;
            }
            case ADMIN -> defaultAdminRecipientId;
        };
    }
    
    private boolean isCriticalFailure(Exception e) {
        // Critical failures that shouldn't be retried
        return e instanceof IllegalArgumentException ||
               e instanceof SecurityException ||
               e.getMessage().contains("invalid recipient") ||
               e.getMessage().contains("malformed template");
    }

}