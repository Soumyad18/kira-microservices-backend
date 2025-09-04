package com.example.kira.authservice.controller;

import com.example.kira.authservice.data.dto.ActivationRequestDTO;
import com.example.kira.authservice.data.dto.ActivationResponseDTO;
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
    public ResponseEntity<ActivationResponseDTO> activateUser(@RequestBody ActivationRequestDTO activationRequest) {
        try {
            String userId = activationRequest.getUserId();
            String email = activationRequest.getEmail();

            logger.debug("Activation request received - userId: {}, email: {}", userId, email);

            if ((userId == null || userId.trim().isEmpty()) &&
                    (email == null || email.trim().isEmpty())) {
                ActivationResponseDTO response = new ActivationResponseDTO(
                        false,
                        "Either userId or email must be provided",
                        "BAD_REQUEST"
                );
                return ResponseEntity.badRequest().body(response);
            }

            ActivationService.ActivationResult result = activationService.activateUser(userId, email);

            if (result.isSuccess()) {
                ActivationResponseDTO response = new ActivationResponseDTO(
                        true,
                        "User activated successfully. You can now login.",
                        "ACTIVATED"
                );
                return ResponseEntity.ok().body(response);
            } else {
                String status = "FAILED";
                if ("User already activated".equals(result.getMessage())) {
                    status = "ALREADY_ACTIVATED";
                } else if ("User not found".equals(result.getMessage())) {
                    status = "NOT_FOUND";
                } else if ("Invalid user ID format".equals(result.getMessage())) {
                    status = "INVALID_ID";
                }

                ActivationResponseDTO response = new ActivationResponseDTO(
                        false,
                        result.getMessage(),
                        status
                );
                return ResponseEntity.badRequest().body(response);
            }

        } catch (Exception e) {
            logger.error("Error in activation endpoint", e);
            ActivationResponseDTO response = new ActivationResponseDTO(
                    false,
                    "Failed to activate user: " + e.getMessage(),
                    "SERVER_ERROR"
            );
            return ResponseEntity.internalServerError().body(response);
        }
    }
}