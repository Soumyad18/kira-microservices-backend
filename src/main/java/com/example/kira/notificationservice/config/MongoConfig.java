package com.example.kira.notificationservice.config;

import com.example.kira.notificationservice.utility.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

import java.util.Optional;

@Configuration
@EnableMongoAuditing
@RequiredArgsConstructor
public class MongoConfig {
    
    private final JwtUtil jwtUtil;
    
    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> Optional.ofNullable(jwtUtil.getCurrentUserId()).or(() -> Optional.of("system"));
    }
}