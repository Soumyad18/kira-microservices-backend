package com.example.kira.authservice.controller;

import com.example.kira.authservice.data.dto.*;
import com.example.kira.authservice.service.AuthService;
import com.example.kira.authservice.service.RefreshTokenService;
import com.example.kira.authservice.service.IUserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;
    private final RefreshTokenService refreshTokenService;
    private final IUserService IUserService;

    public AuthController(AuthService authService, RefreshTokenService refreshTokenService, IUserService IUserService) {
        this.authService = authService;
        this.refreshTokenService = refreshTokenService;
        this.IUserService = IUserService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponseDTO<UserResponseDTO>> registerUser(
            @Valid @RequestBody RegisterRequestDTO registerRequest) {

        logger.info("Received registration request for email: {}", registerRequest.getEmail());

        try {
            UserResponseDTO userResponse = IUserService.registerUser(registerRequest);

            ApiResponseDTO<UserResponseDTO> response = ApiResponseDTO.success(
                    "User registered successfully. Please wait for activation.",
                    userResponse
            );

            logger.info("Registration successful for user ID: {}", userResponse.getUserId());
            return new ResponseEntity<>(response, HttpStatus.CREATED);

        } catch (Exception e) {
            logger.error("Registration failed for email: {}", registerRequest.getEmail(), e);
            throw e; // Let GlobalExceptionHandler handle it
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO loginRequest) {
        try {
            logger.debug("Login request received for email: {}", loginRequest.getEmail());
            var response = authService.login(loginRequest);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Login failed for email: {}", loginRequest.getEmail(), e);

            // Check if it's a token expiration error
            if (e.getMessage().contains("expired") || e.getMessage().contains("JWT expired")) {
                return ResponseEntity.status(401).body("Token expired. Please use refresh token endpoint.");
            }

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/login/refreshtoken")
    public ResponseEntity<?> refreshToken(@RequestBody RefreshTokenRequestDTO refreshTokenRequest) {
        try {
            logger.debug("Refresh token request received");

            if (refreshTokenRequest.getRefreshToken() == null || refreshTokenRequest.getRefreshToken().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Token is required");
            }

            var response = refreshTokenService.refreshToken(refreshTokenRequest.getRefreshToken());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Refresh token failed", e);

            if (e.getMessage().contains("expired") || e.getMessage().contains("too old")) {
                return ResponseEntity.status(401).body("Token is too old. Please login again.");
            }

            if (e.getMessage().contains("not expired")) {
                return ResponseEntity.badRequest().body("Token is not expired. No need to refresh.");
            }

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    // Add these methods to your AuthController

    @PostMapping("/logout")
    public ResponseEntity<ApiResponseDTO<LogoutResponseDTO>> logout(
            @RequestHeader("Authorization") String authorizationHeader) {

        try {
            logger.info("Logout request received");

            // Extract token from Authorization header
            if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
                return ResponseEntity.badRequest().body(
                        ApiResponseDTO.error("Invalid Authorization header", "AUTH_001")
                );
            }

            String token = authorizationHeader.substring(7);
            authService.logout(token);

            LogoutResponseDTO logoutResponse = new LogoutResponseDTO("User logged out successfully");
            ApiResponseDTO<LogoutResponseDTO> response = ApiResponseDTO.success(
                    "Logout successful",
                    logoutResponse
            );

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Logout failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponseDTO.error("Logout failed: " + e.getMessage(), "LOGOUT_ERROR"));
        }
    }

    @GetMapping("/userprofile")
    public ResponseEntity<ApiResponseDTO<UserProfileResponseDTO>> getUserProfile(
            @RequestHeader("Authorization") String authorizationHeader) {

        try {
            logger.info("User profile request received");

            // Extract token from Authorization header
            if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
                return ResponseEntity.badRequest().body(
                        ApiResponseDTO.error("Invalid Authorization header", "AUTH_001")
                );
            }

            String token = authorizationHeader.substring(7);
            UserProfileResponseDTO userProfile = authService.getUserProfile(token);

            ApiResponseDTO<UserProfileResponseDTO> response = ApiResponseDTO.success(
                    "User profile retrieved successfully",
                    userProfile
            );

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Failed to retrieve user profile", e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponseDTO.error("Authentication failed: " + e.getMessage(), "AUTH_ERROR_001"));
        }
    }

}