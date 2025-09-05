package com.example.kira.authservice.data.dto;

public class LogoutResponseDTO {
    private String message;

    public LogoutResponseDTO(String message) {
        this.message = message;
    }

    // Getters and setters
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}