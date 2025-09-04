package com.example.kira.authservice.data.dto;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

public class UserResponseDTO {

    private UUID userId;
    private String email;
    private Boolean isActive;
    private Set<RoleResponseDTO> roles;
    private LocalDateTime createdAt;

    // Constructors
    public UserResponseDTO() {
    }

    public UserResponseDTO(UUID userId, String email, Boolean isActive,
                           Set<RoleResponseDTO> roles, LocalDateTime createdAt) {
        this.userId = userId;
        this.email = email;
        this.isActive = isActive;
        this.roles = roles;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Set<RoleResponseDTO> getRoles() {
        return roles;
    }

    public void setRoles(Set<RoleResponseDTO> roles) {
        this.roles = roles;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}