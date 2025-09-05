package com.example.kira.vendor_service.feign;

import com.example.kira.vendor_service.config.FeignClientConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;


@FeignClient(
        name = "kira.authservice",
        url = "${auth.service.url}",
        configuration = FeignClientConfig.class
)
public interface AuthServiceClient {

    @GetMapping("/api/auth/validate-token")
    ApiResponse<AuthUserResponse> validateToken(@RequestHeader("Authorization") String token);
}