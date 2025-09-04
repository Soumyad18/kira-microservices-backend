package com.example.kira.notificationservice.controller;

import com.example.kira.notificationservice.data.dao.NotificationDao;
import com.example.kira.notificationservice.service.provider.EmailProvider;
import com.example.kira.notificationservice.service.provider.SmsProvider;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Health", description = "System health monitoring operations")
public class HealthController {
    
    private final EmailProvider emailProvider;
    private final SmsProvider smsProvider;
    private final RedisTemplate<String, Object> redisTemplate;
    private final NotificationDao notificationDao;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    
    @Operation(
        summary = "System Health Check",
        description = "Get comprehensive health status of all system components"
    )
    @ApiResponse(responseCode = "200", description = "Health status retrieved")
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        boolean emailHealthy = emailProvider.isHealthy();
        boolean smsHealthy = smsProvider.isHealthy();
        boolean redisHealthy = isRedisHealthy();
        boolean mongoHealthy = isMongoHealthy();
        boolean kafkaHealthy = isKafkaHealthy();
        
        boolean overallHealthy = emailHealthy && smsHealthy && redisHealthy && mongoHealthy && kafkaHealthy;
        
        Map<String, Object> health = Map.of(
            "status", overallHealthy ? "UP" : "DOWN",
            "components", Map.of(
                "email", Map.of("status", emailHealthy ? "UP" : "DOWN"),
                "sms", Map.of("status", smsHealthy ? "UP" : "DOWN"),
                "redis", Map.of("status", redisHealthy ? "UP" : "DOWN"),
                "mongodb", Map.of("status", mongoHealthy ? "UP" : "DOWN"),
                "kafka", Map.of("status", kafkaHealthy ? "UP" : "DOWN")
            )
        );
        return ResponseEntity.ok(health);
    }
    
    private boolean isRedisHealthy() {
        try {
            String result = redisTemplate.getConnectionFactory().getConnection().ping();
            return "PONG".equals(result);
        } catch (Exception e) {
            return false;
        }
    }
    
    private boolean isMongoHealthy() {
        try {
            notificationDao.findByStatus(com.example.kira.notificationservice.data.db.enums.NotificationStatus.PENDING);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    private boolean isKafkaHealthy() {
        try {
            kafkaTemplate.getProducerFactory().createProducer().partitionsFor("health-check");
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}