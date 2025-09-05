package com.example.kira.vendor_service.util;

import com.example.kira.vendor_service.advice.exception.AuthenticationException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

@Component
public class JwtUtil {
    private static final Logger logger = LoggerFactory.getLogger(JwtUtil.class);


    private final SecretKey signingKey;

    // Remove @Value from constructor parameter and use it in the method instead
    public JwtUtil(@Value("${jwt.secret}") String secret) {
        // Convert the secret string to SecretKey
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    private SecretKey getSigningKey() {
        return signingKey;
    }

    public Claims extractAllClaims(String token) {
        try {
            Claims claims = Jwts.parser()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            logger.debug("Successfully extracted claims: {}", claims);
            logger.debug("All claim keys: {}", claims.keySet());

            // Specifically check for roles claim
            Object rolesClaim = claims.get("roles");
            logger.debug("Roles claim value: {}", rolesClaim);
            logger.debug("Roles claim type: {}", rolesClaim != null ? rolesClaim.getClass().getName() : "null");

            return claims;
        } catch (Exception e) {
            logger.error("Error extracting claims from token: {}", e.getMessage(), e);
            throw new AuthenticationException("Invalid token: " + e.getMessage());
        }
    }

    public boolean validateToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody(); // Parse and get claims

            // NOW check if the token is expired
            return !claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return false;
        }

    }

    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    public Object extractRole(String token) {
        Claims claims = extractAllClaims(token);

        logger.debug("All claims in token: {}", claims);
        logger.debug("Claim keys: {}", claims.keySet());

        // Check for "roles" claim (array) - THIS IS WHAT YOUR TOKEN HAS
        List<String> roles = claims.get("roles", List.class);
        if (roles != null && !roles.isEmpty()) {
            logger.debug("Found roles list: {}", roles);
            return roles;
        }

        // Check for "role" claim (string)
        String role = claims.get("role", String.class);
        if (role != null && !role.trim().isEmpty()) {
            logger.debug("Found role string: {}", role);
            return role;
        }

        // Check for other common role claim names
        role = claims.get("authority", String.class);
        if (role != null && !role.trim().isEmpty()) {
            logger.debug("Found authority: {}", role);
            return role;
        }

        List<String> authorities = claims.get("authorities", List.class);
        if (authorities != null && !authorities.isEmpty()) {
            logger.debug("Found authorities list: {}", authorities);
            return authorities;
        }

        logger.warn("No role information found in token claims");
        return null;
    }

    public String extractUserId(String token) {
        return extractAllClaims(token).get("userId", String.class);
    }

    public boolean isTokenExpired(String token) {
        return extractAllClaims(token).getExpiration().before(new Date());
    }


    public String extractVendorId(String token) {
        Claims claims = extractAllClaims(token);

        // Check if vendorId claim exists
        String vendorId = claims.get("vendorId", String.class);
        if (vendorId != null) {
            return vendorId;
        }

        // If vendorId doesn't exist, check for vendor_id or other variations
        vendorId = claims.get("vendor_id", String.class);
        if (vendorId != null) {
            return vendorId;
        }

        // If no vendorId found, throw exception or return null
        throw new AuthenticationException("Vendor ID not found in token");
    }
}