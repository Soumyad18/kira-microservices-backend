package com.example.kira.authservice.controller;

import com.example.kira.authservice.data.dto.*;
import com.example.kira.authservice.service.AuthService;
import com.example.kira.authservice.service.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final UserService userService;
    private final AuthService authService;

    public AuthController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }


    @PostMapping("/register")
    public ResponseEntity<ApiResponseDTO<UserResponseDTO>> registerUser(
            @Valid @RequestBody RegisterRequestDTO registerRequest) {

        logger.info("Received registration request for email: {}", registerRequest.getEmail());

        try {
            UserResponseDTO userResponse = userService.registerUser(registerRequest);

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
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO loginRequest) {
        LoginResponseDTO loginResponse = authService.login(loginRequest);
        return ResponseEntity.ok(loginResponse);
    }
}