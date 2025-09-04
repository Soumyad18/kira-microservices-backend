package com.example.kira.vendor_service.feign;



import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "auth-service", url = "${auth.service.url}")
public interface AuthServiceClient {
    // This endpoint must exist in your auth-service.
    // It validates the token and returns the user's details.
    @GetMapping("/api/auth/validate-token")
    AuthUserResponse validateToken(@RequestHeader("Authorization") String token);
}