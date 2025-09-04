package com.example.kira.authservice.data.dto;

public class ActivationResponseDTO {
    private boolean success;
    private String message;
    private String status;

    // Constructors
    public ActivationResponseDTO() {}

    public ActivationResponseDTO(boolean success, String message, String status) {
        this.success = success;
        this.message = message;
        this.status = status;
    }

    // Getters and setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}