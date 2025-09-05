package com.example.kira.authservice.controller;

import com.example.kira.authservice.data.dto.ActivationRequestDTO;
import com.example.kira.authservice.service.ActivationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class ActivationController {

    private static final Logger logger = LoggerFactory.getLogger(ActivationController.class);

    private final ActivationService activationService;

    public ActivationController(ActivationService activationService) {
        this.activationService = activationService;
    }

    @PostMapping("/activate")
    public ResponseEntity<?> activateUser(@RequestBody ActivationRequestDTO activationRequest) {
        try {
            String userId = activationRequest.getUserId();
            String email = activationRequest.getEmail();

            logger.debug("Activation request received - userId: {}, email: {}", userId, email);

            if ((userId == null || userId.trim().isEmpty()) &&
                    (email == null || email.trim().isEmpty())) {
                return ResponseEntity.badRequest().body("Either userId or email must be provided");
            }

            ActivationService.ActivationResult result = activationService.activateUser(userId, email);

            if (result.isSuccess()) {
                return ResponseEntity.ok().body("User activated successfully. You can now login.");
            } else {
                // Return specific messages based on the failure reason
                if ("User already activated".equals(result.getMessage())) {
                    return ResponseEntity.badRequest().body("User already activated");
                } else if ("User not found".equals(result.getMessage())) {
                    return ResponseEntity.badRequest().body("User not found");
                } else if ("Invalid user ID format".equals(result.getMessage())) {
                    return ResponseEntity.badRequest().body("Invalid user ID format");
                } else {
                    return ResponseEntity.badRequest().body(result.getMessage());
                }
            }

        } catch (Exception e) {
            logger.error("Error in activation endpoint", e);
            return ResponseEntity.internalServerError().body("Failed to activate user: " + e.getMessage());
        }
    }

    // Alternative endpoint for email-only activation (if needed)
    @PostMapping("/activate/email")
    public ResponseEntity<?> activateUserByEmail(@RequestParam String email) {
        try {
            logger.debug("Email activation request received: {}", email);

            if (email == null || email.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Email must be provided");
            }

            ActivationService.ActivationResult result = activationService.activateUser(null, email);

            if (result.isSuccess()) {
                return ResponseEntity.ok().body("User activated successfully. You can now login.");
            } else {
                return ResponseEntity.badRequest().body(result.getMessage());
            }

        } catch (Exception e) {
            logger.error("Error in email activation endpoint", e);
            return ResponseEntity.internalServerError().body("Failed to activate user: " + e.getMessage());
        }
    }
}