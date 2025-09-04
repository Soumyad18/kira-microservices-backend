package com.example.kira.notificationservice.utility;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

/**
 * Utility class for structured logging across the notification service
 */
@Slf4j
@Component
public class LoggingUtility {
    
    /**
     * Log method entry with context
     */
    public static void logMethodEntry(String methodName, String className, Map<String, Object> context) {
        log.debug("Method Entry: {}.{} | Context: {}", className, methodName, context);
    }
    
    /**
     * Log method exit with context and execution time
     */
    public static void logMethodExit(String methodName, String className, long executionTimeMs, Map<String, Object> context) {
        log.debug("Method Exit: {}.{} | Execution Time: {}ms | Context: {}", 
                 className, methodName, executionTimeMs, context);
    }
    
    /**
     * Log business operation with structured data
     */
    public static void logBusinessOperation(String operation, String entityType, String entityId, Map<String, Object> details) {
        log.info("Business Operation: {} | Entity: {} | ID: {} | Details: {}", 
                operation, entityType, entityId, details);
    }
    
    /**
     * Log external service call
     */
    public static void logExternalServiceCall(String serviceName, String operation, String endpoint, Map<String, Object> requestData) {
        log.info("External Service Call: {} | Operation: {} | Endpoint: {} | Request: {}", 
                serviceName, operation, endpoint, requestData);
    }
    
    /**
     * Log external service response
     */
    public static void logExternalServiceResponse(String serviceName, String operation, int statusCode, long responseTimeMs) {
        log.info("External Service Response: {} | Operation: {} | Status: {} | Response Time: {}ms", 
                serviceName, operation, statusCode, responseTimeMs);
    }
    
    /**
     * Log cache operation
     */
    public static void logCacheOperation(String operation, String cacheName, String key, boolean success) {
        log.debug("Cache Operation: {} | Cache: {} | Key: {} | Success: {}", 
                operation, cacheName, key, success);
    }
    
    /**
     * Log notification dispatch
     */
    public static void logNotificationDispatch(String notificationId, String channel, String recipient, String status) {
        log.info("Notification Dispatch: {} | Channel: {} | Recipient: {} | Status: {}", 
                notificationId, channel, recipient, status);
    }
    
    /**
     * Log error with context
     */
    public static void logError(String operation, String errorType, String errorMessage, Map<String, Object> context, Throwable throwable) {
        log.error("Error in {} | Type: {} | Message: {} | Context: {}", 
                operation, errorType, errorMessage, context, throwable);
    }
    
    /**
     * Log performance metric
     */
    public static void logPerformanceMetric(String metricName, String operation, long value, String unit) {
        log.info("Performance Metric: {} | Operation: {} | Value: {} {}", 
                metricName, operation, value, unit);
    }
    
    /**
     * Generate correlation ID for request tracing
     */
    public static String generateCorrelationId() {
        return UUID.randomUUID().toString();
    }
}

