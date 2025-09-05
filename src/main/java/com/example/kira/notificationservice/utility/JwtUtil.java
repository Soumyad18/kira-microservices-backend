package com.example.kira.notificationservice.utility;

import com.auth0.jwt.JWT;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.kira.notificationservice.data.db.enums.Role;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class JwtUtil {
    
    public String getCurrentCustomerId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof String token) {
            try {
                DecodedJWT jwt = JWT.decode(token);
                return jwt.getSubject();
            } catch (Exception e) {
                log.error("Failed to extract customer ID from JWT", e);
            }
        }
        return null;
    }
    
    public Role getCurrentRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof String token) {
            try {
                DecodedJWT jwt = JWT.decode(token);
                String role = jwt.getClaim("role").asString();
                return Role.valueOf(role.toUpperCase());
            } catch (Exception e) {
                log.error("Failed to extract role from JWT", e);
            }
        }
        return null;
    }
    
    public String getCurrentCustomerIdFromToken(String token) {
        try {
            DecodedJWT jwt = JWT.decode(token);
            return jwt.getSubject();
        } catch (Exception e) {
            log.error("Failed to extract customer ID from token", e);
            return null;
        }
    }
}