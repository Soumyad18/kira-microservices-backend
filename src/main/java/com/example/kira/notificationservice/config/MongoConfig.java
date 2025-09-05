package com.example.kira.notificationservice.config;

import com.example.kira.notificationservice.utility.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

import java.util.Optional;

@Slf4j
@Configuration
@EnableMongoAuditing
@RequiredArgsConstructor
public class MongoConfig {
    
    private final JwtUtil jwtUtil;
    
    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> {
            try {
                return Optional.ofNullable(jwtUtil.getCurrentCustomerId()).or(() -> Optional.of("system"));
            } catch (Exception e) {
                log.warn("Failed to get current customer ID for auditing, using 'system'", e);
                return Optional.of("system");
            }
        };
    }
}