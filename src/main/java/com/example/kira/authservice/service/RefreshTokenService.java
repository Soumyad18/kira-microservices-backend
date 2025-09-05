package com.example.kira.authservice.service;

import com.example.kira.authservice.data.db.model.UserInfo;
import com.example.kira.authservice.data.db.repository.IUserRepository;
import com.example.kira.authservice.data.dto.LoginResponseDTO;
import com.example.kira.authservice.util.JwtTokenUtil;
import io.jsonwebtoken.ExpiredJwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RefreshTokenService {

    private static final Logger logger = LoggerFactory.getLogger(RefreshTokenService.class);

    private final JwtTokenUtil jwtTokenUtil;
    private final IUserRepository userRepository;

    public RefreshTokenService(JwtTokenUtil jwtTokenUtil, IUserRepository userRepository) {
        this.jwtTokenUtil = jwtTokenUtil;
        this.userRepository = userRepository;
    }

    public LoginResponseDTO refreshToken(String oldToken) {
        try {
            logger.debug("Attempting to refresh token");

            // Check if token is expired
            if (!jwtTokenUtil.isTokenExpired(oldToken)) {
                logger.warn("Token is not expired, cannot refresh");
                throw new RuntimeException("Token is not expired. No need to refresh.");
            }

            // Extract user information from the expired token
            String email;
            String userId;
            List<String> roles;

            try {
                email = jwtTokenUtil.getEmailFromToken(oldToken);
                userId = jwtTokenUtil.getUserIdFromToken(oldToken);
                roles = jwtTokenUtil.getRolesFromToken(oldToken);
            } catch (ExpiredJwtException e) {
                // Even if token is expired, we can still extract claims from the exception
                email = e.getClaims().get("email", String.class);
                userId = e.getClaims().get("userId", String.class);
                roles = e.getClaims().get("roles", List.class);
            }

            // Create a final copy of email for use in lambda
            final String userEmail = email;

            // Verify user exists and is active
            UserInfo user = userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> {
                        logger.error("User not found for refresh token: {}", userEmail);
                        return new RuntimeException("User not found");
                    });

            if (!user.getIsActive()) {
                logger.warn("User account is not active: {}", userEmail);
                throw new RuntimeException("User account is not active");
            }

            // Generate new access token
            String newToken = jwtTokenUtil.generateToken(userEmail, userId, roles);

            logger.debug("Token refreshed successfully for user: {}", userEmail);

            // Return new access token
            return new LoginResponseDTO(newToken, "Bearer");

        } catch (ExpiredJwtException e) {
            logger.warn("Token is too old to refresh");
            throw new RuntimeException("Token is too old. Please login again.");
        } catch (Exception e) {
            logger.error("Token refresh failed", e);
            throw new RuntimeException("Token refresh failed: " + e.getMessage(), e);
        }
    }
}