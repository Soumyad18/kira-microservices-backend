package com.example.kira.authservice.service;

import com.example.kira.authservice.data.db.model.UserInfo;
import com.example.kira.authservice.data.db.repository.IUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class ActivationService {

    private static final Logger logger = LoggerFactory.getLogger(ActivationService.class);

    private final IUserRepository IUserRepository;

    public ActivationService(IUserRepository IUserRepository) {
        this.IUserRepository = IUserRepository;
    }

    @Transactional
    public ActivationResult activateUser(String userId, String email) {
        try {
            // Priority: Use userId if provided, otherwise use email
            if (userId != null && !userId.trim().isEmpty()) {
                return activateUserById(userId);
            } else if (email != null && !email.trim().isEmpty()) {
                return activateUserByEmail(email);
            } else {
                logger.warn("Neither userId nor email provided for activation");
                return new ActivationResult(false, "Either userId or email must be provided");
            }

        } catch (Exception e) {
            logger.error("Error activating user: userId={}, email={}", userId, email, e);
            return new ActivationResult(false, "Failed to activate user: " + e.getMessage());
        }
    }

    private ActivationResult activateUserById(String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);

            // Check if user exists
            Optional<UserInfo> userOptional = IUserRepository.findById(userUuid);
            if (userOptional.isEmpty()) {
                logger.warn("User not found for activation by ID: {}", userId);
                return new ActivationResult(false, "User not found");
            }

            UserInfo user = userOptional.get();

            // Check if user is already active
            if (user.getIsActive()) {
                logger.warn("User is already active: {}", userId);
                return new ActivationResult(false, "User already activated");
            }

            // Activate user
            int updatedRows = IUserRepository.activateUser(userUuid);
            if (updatedRows > 0) {
                logger.info("User activated successfully by ID: {}", userId);
                return new ActivationResult(true, "User activated successfully");
            }

            logger.warn("Failed to activate user by ID: {}", userId);
            return new ActivationResult(false, "Failed to activate user");

        } catch (IllegalArgumentException e) {
            logger.warn("Invalid UUID format: {}", userId);
            return new ActivationResult(false, "Invalid user ID format");
        }
    }

    private ActivationResult activateUserByEmail(String email) {
        try {
            // Check if user exists
            Optional<UserInfo> userOptional = IUserRepository.findByEmail(email);
            if (userOptional.isEmpty()) {
                logger.warn("User not found for activation by email: {}", email);
                return new ActivationResult(false, "User not found");
            }

            UserInfo user = userOptional.get();

            // Check if user is already active
            if (user.getIsActive()) {
                logger.warn("User is already active: {}", email);
                return new ActivationResult(false, "User already activated");
            }

            // Activate user
            int updatedRows = IUserRepository.activateUserByEmail(email);
            if (updatedRows > 0) {
                logger.info("User activated successfully by email: {}", email);
                return new ActivationResult(true, "User activated successfully");
            }

            logger.warn("Failed to activate user by email: {}", email);
            return new ActivationResult(false, "Failed to activate user");

        } catch (Exception e) {
            logger.error("Error activating user by email: {}", email, e);
            return new ActivationResult(false, "Failed to activate user by email");
        }
    }

    public boolean isUserActive(String email) {
        Optional<UserInfo> userOptional = IUserRepository.findByEmail(email);
        return userOptional.map(UserInfo::getIsActive).orElse(false);
    }

    // Inner class to hold activation result
    public static class ActivationResult {
        private final boolean success;
        private final String message;

        public ActivationResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }
    }
}