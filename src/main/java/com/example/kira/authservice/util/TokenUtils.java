package com.example.kira.authservice.util;

import org.springframework.stereotype.Component;

@Component
public class TokenUtils {

    private final JwtTokenUtil jwtTokenUtil;

    public TokenUtils(JwtTokenUtil jwtTokenUtil) {
        this.jwtTokenUtil = jwtTokenUtil;
    }

    public String getUserIdFromToken(String authHeader) {
        String token = extractToken(authHeader);
        return jwtTokenUtil.getUserIdFromToken(token);
    }

    public String getEmailFromToken(String authHeader) {
        String token = extractToken(authHeader);
        return jwtTokenUtil.getEmailFromToken(token);
    }

    private String extractToken(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return authHeader;
    }
}