package com.example.kira.notificationservice.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Configuration;

import java.lang.reflect.Method;

@Slf4j
@Configuration
public class AsyncExceptionHandler implements AsyncUncaughtExceptionHandler {
    
    @Override
    public void handleUncaughtException(Throwable throwable, Method method, Object... objects) {
        log.error("Async method {} failed with parameters {}", 
                 method.getName(), objects, throwable);
        
        // Could implement additional logic like:
        // - Send alert to monitoring system
        // - Store failed async operations for retry
        // - Update metrics for async failures
    }
}