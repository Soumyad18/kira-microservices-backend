package com.example.kira.notificationservice.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "vendor-service", url = "${services.vendor-service.url}")
public interface VendorServiceClient {
    
    @GetMapping("/api/vendors/{vendorId}/contact")
    @CircuitBreaker(name = "vendor-service")
    @Retry(name = "vendor-service")
    VendorContact getVendorContact(@PathVariable String vendorId);
    
    record VendorContact(String email, String phone) {}
}