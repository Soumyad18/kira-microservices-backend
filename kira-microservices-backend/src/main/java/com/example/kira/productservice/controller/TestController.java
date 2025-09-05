package com.example.kira.productservice.controller;

import com.example.kira.productservice.util.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/test")
public class TestController {

    private final JwtUtil jwtUtil;

    public TestController(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    /**
     * Temporary endpoint to generate JWT for local testing.
     * Example:
     * GET /api/test/token?username=vendorUser&roles=VENDOR,ADMIN
     *
     * @param username the username to encode in the token
     * @param roles    comma-separated roles (e.g., VENDOR,ADMIN)
     * @return JWT token string in JSON
     */
    @GetMapping("/token")
    public Map<String, Object> generateToken(@RequestParam String username,
                                             @RequestParam List<String> roles) {
        String token = jwtUtil.generateToken(username, roles);

        return Map.of(
                "username", username,
                "roles", roles,
                "token", token
        );
    }

    // Response DTO for better clarity in Postman
    public static class TokenResponse {
        private String username;
        private List<String> roles;
        private String token;

        public TokenResponse(String username, List<String> roles, String token) {
            this.username = username;
            this.roles = roles;
            this.token = token;
        }

        public String getUsername() {
            return username;
        }

        public List<String> getRoles() {
            return roles;
        }

        public String getToken() {
            return token;
        }
    }
}

