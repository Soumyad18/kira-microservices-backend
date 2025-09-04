package com.example.kira.notificationservice.service;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Slf4j
@Service
public class RateLimitService {
    
    private final ConcurrentMap<String, Bucket> buckets = new ConcurrentHashMap<>();
    
    public boolean isAllowed(String key, int requestsPerMinute) {
        Bucket bucket = buckets.computeIfAbsent(key, k -> createBucket(requestsPerMinute));
        return bucket.tryConsume(1);
    }
    
    public boolean isAllowedForNotification(String recipientId) {
        return isAllowed("notification:" + recipientId, 10); // 10 notifications per minute per recipient
    }
    
    public boolean isAllowedForApi(String clientId) {
        return isAllowed("api:" + clientId, 100); // 100 API calls per minute per client
    }
    
    private Bucket createBucket(int requestsPerMinute) {
        Bandwidth limit = Bandwidth.classic(requestsPerMinute, Refill.intervally(requestsPerMinute, Duration.ofMinutes(1)));
        return Bucket.builder()
            .addLimit(limit)
            .build();
    }
}