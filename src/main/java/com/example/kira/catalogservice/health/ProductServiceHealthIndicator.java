package com.example.kira.catalogservice.health;

import com.example.kira.catalogservice.feign.ProductClient;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

/**
 * Health indicator for the Product Service.
 */

@Component
@RequiredArgsConstructor
public class ProductServiceHealthIndicator implements HealthIndicator {
    private final ProductClient productClient;

    @Override
    public Health health() {
        try {
            // A lightweight check to verify the service is responsive
            productClient.healthCheck();
            return Health.up()
                    .withDetail("status", "Service is available")
                    .build();
        } catch (FeignException e) {
            return Health.down(e)
                    .withDetail("error", "Service unavailable: " + e.getMessage())
                    .build();
        } catch (Exception e) {
            return Health.down(e)
                    .withDetail("error", "Unexpected error: " + e.getMessage())
                    .build();
        }
    }
}