package com.example.kira.notificationservice.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "customer-service", url = "${services.customer-service.url}")
public interface CustomerServiceClient {
    
    @GetMapping("/api/customers/{customerId}/contact")
    @CircuitBreaker(name = "customer-service")
    @Retry(name = "customer-service")
    CustomerContact getCustomerContact(@PathVariable String customerId);
    
    record CustomerContact(String email, String phone) {}
}