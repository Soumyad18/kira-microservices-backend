package com.example.kira.notificationservice.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service", url = "${services.user-service.url}")
public interface UserServiceClient {
    
    @GetMapping("/api/users/{userId}/contact")
    @CircuitBreaker(name = "user-service")
    @Retry(name = "user-service")
    UserContact getUserContact(@PathVariable String userId);
    
    record UserContact(String email, String phone) {}
}