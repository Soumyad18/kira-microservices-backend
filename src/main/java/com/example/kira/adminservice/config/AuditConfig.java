package com.example.kira.adminservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;

import java.util.Optional;


@Configuration
public class AuditConfig {

    @Bean("auditorProvider")
    public AuditorAware<String> auditorProvider() {
        return () -> {
            // TODO: Replace with actual user from SecurityContext or other source
            // For now returning static string or empty:
            return Optional.of("system-user"); // example static user
        };
    }
}