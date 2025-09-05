package com.example.kira.notificationservice.service;

import com.example.kira.notificationservice.data.db.enums.Channel;
import com.example.kira.notificationservice.data.db.enums.EventType;
import com.example.kira.notificationservice.data.db.enums.Role;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class MetricsService {
    
    private final MeterRegistry meterRegistry;
    private final ConcurrentHashMap<String, Counter> counterCache = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Timer> timerCache = new ConcurrentHashMap<>();
    
    public void incrementEventProcessed(EventType eventType) {
        getOrCreateCounter("notification.events.processed", "event_type", eventType.getValue()).increment();
    }
    
    public void incrementNotificationSent(Channel channel, EventType eventType) {
        getOrCreateCounter("notification.sent", "channel", channel.name(), "event_type", eventType.getValue()).increment();
    }
    
    public void incrementNotificationFailed(Channel channel, EventType eventType) {
        getOrCreateCounter("notification.failed", "channel", channel.name(), "event_type", eventType.getValue()).increment();
    }
    
    public Timer.Sample startNotificationTimer() {
        return Timer.start(meterRegistry);
    }
    
    public void recordNotificationTime(Timer.Sample sample, Channel channel) {
        sample.stop(getOrCreateTimer("notification.processing.time", "channel", channel.name()));
    }
    
    public void incrementCacheHit(String cacheName) {
        getOrCreateCounter("cache.hits", "cache", cacheName).increment();
    }
    
    public void incrementCacheMiss(String cacheName) {
        getOrCreateCounter("cache.misses", "cache", cacheName).increment();
    }
    
    public void incrementCacheEviction(String cacheName) {
        getOrCreateCounter("cache.evictions", "cache", cacheName).increment();
    }
    
    public void incrementDlqMessage(String originalTopic) {
        getOrCreateCounter("dlq.messages.sent", "original_topic", originalTopic).increment();
    }
    
    public void incrementDlqFailure(String originalTopic) {
        getOrCreateCounter("dlq.send.failures", "original_topic", originalTopic).increment();
    }
    
    public void incrementDlqProcessed(String originalTopic) {
        getOrCreateCounter("dlq.messages.processed", "original_topic", originalTopic).increment();
    }
    
    public void incrementRetryAttempt(String topic, int attemptNumber) {
        getOrCreateCounter("kafka.retry.attempts", "topic", topic, "attempt", String.valueOf(attemptNumber)).increment();
    }
    
    // Business Metrics
    public void recordNotificationDeliveryRate(Channel channel, boolean delivered) {
        getOrCreateCounter("notification.delivery.rate", "channel", channel.name(), "delivered", String.valueOf(delivered)).increment();
    }
    
    public void recordCustomerEngagement(String customerId, EventType eventType) {
        getOrCreateCounter("customer.engagement", "customer_id", customerId, "event_type", eventType.getValue()).increment();
    }
    
    public void recordChannelPreference(Channel channel, Role role) {
        getOrCreateCounter("channel.preference", "channel", channel.name(), "role", role.name()).increment();
    }
    
    public void recordNotificationLatency(EventType eventType, long latencyMs) {
        getOrCreateTimer("notification.end.to.end.latency", "event_type", eventType.getValue())
            .record(latencyMs, java.util.concurrent.TimeUnit.MILLISECONDS);
    }
    
    private Counter getOrCreateCounter(String name, String... tags) {
        String key = buildKey(name, tags);
        return counterCache.computeIfAbsent(key, k -> {
            Counter.Builder builder = Counter.builder(name);
            for (int i = 0; i < tags.length; i += 2) {
                builder.tag(tags[i], tags[i + 1]);
            }
            return builder.register(meterRegistry);
        });
    }
    
    private Timer getOrCreateTimer(String name, String... tags) {
        String key = buildKey(name, tags);
        return timerCache.computeIfAbsent(key, k -> {
            Timer.Builder builder = Timer.builder(name);
            for (int i = 0; i < tags.length; i += 2) {
                builder.tag(tags[i], tags[i + 1]);
            }
            return builder.register(meterRegistry);
        });
    }
    
    private String buildKey(String name, String... tags) {
        StringBuilder sb = new StringBuilder(name);
        for (int i = 0; i < tags.length; i += 2) {
            sb.append(":").append(tags[i]).append("=").append(tags[i + 1]);
        }
        return sb.toString();
    }
    
    public MeterRegistry getMeterRegistry() {
        return meterRegistry;
    }
}