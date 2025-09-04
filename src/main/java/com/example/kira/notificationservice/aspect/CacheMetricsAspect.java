package com.example.kira.notificationservice.aspect;

import com.example.kira.notificationservice.service.MetricsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class CacheMetricsAspect {
    
    private final MetricsService metricsService;
    
    @Around("@annotation(cacheable)")
    public Object measureCachePerformance(ProceedingJoinPoint joinPoint, Cacheable cacheable) throws Throwable {
        String cacheName = cacheable.value().length > 0 ? cacheable.value()[0] : "unknown";
        
        try {
            Object result = joinPoint.proceed();
            
            if (result != null) {
                metricsService.incrementCacheHit(cacheName);
                log.debug("Cache hit for cache: {}, method: {}", cacheName, joinPoint.getSignature().getName());
            } else {
                metricsService.incrementCacheMiss(cacheName);
                log.debug("Cache miss for cache: {}, method: {}", cacheName, joinPoint.getSignature().getName());
            }
            
            return result;
        } catch (Exception e) {
            metricsService.incrementCacheMiss(cacheName);
            log.error("Cache operation failed for cache: {}, method: {}", cacheName, joinPoint.getSignature().getName(), e);
            throw e;
        }
    }
}