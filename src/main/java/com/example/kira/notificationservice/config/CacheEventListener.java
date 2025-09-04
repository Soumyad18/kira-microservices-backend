package com.example.kira.notificationservice.config;

import com.example.kira.notificationservice.service.MetricsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CacheEventListener {
    
    private final MetricsService metricsService;
    
    // Temporarily disabled due to missing cache event classes
    // Cache event handling will be re-enabled once proper dependencies are available
    
}