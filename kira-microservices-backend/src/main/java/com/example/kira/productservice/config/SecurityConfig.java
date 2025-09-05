package com.example.kira.productservice.config;

import com.example.kira.productservice.security.JwtAuthorizationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthorizationFilter jwtAuthorizationFilter;

    public SecurityConfig(JwtAuthorizationFilter jwtAuthorizationFilter) {
        this.jwtAuthorizationFilter = jwtAuthorizationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http.csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        // Public health check
                        .requestMatchers("/api/products/ping").permitAll()

                        .requestMatchers("/api/test/token").permitAll()
                        // Create product: VENDOR only
                        .requestMatchers("/api/products").hasRole("VENDOR")

                        // Update stock: ADMIN or VENDOR
                        .requestMatchers("/api/products/*/stock").hasAnyRole("ADMIN", "VENDOR")

                        // Update product completely (PUT): ADMIN or VENDOR
                        .requestMatchers("/api/products/**").hasAnyRole("ADMIN", "VENDOR")

                        // Any other requests require authentication
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthorizationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
