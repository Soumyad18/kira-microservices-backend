package com.example.kira.vendor_service.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

public class FeignClientConfig {
    @Bean
    public RequestInterceptor requestInterceptor() {
        return new RequestInterceptor() {
            @Override
            public void apply(RequestTemplate template) {
                // 1. Get the current HTTP request
                ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
                if (attributes != null) {
                    HttpServletRequest request = attributes.getRequest();
                    // 2. Get the Authorization header from the incoming request
                    String authorizationHeader = request.getHeader("Authorization");
                    // 3. Add it to the request Feign is about to make
                    if (authorizationHeader != null && !authorizationHeader.isBlank()) {
                        template.header("Authorization", authorizationHeader);
                    }
                }
            }
        };
    }
}
