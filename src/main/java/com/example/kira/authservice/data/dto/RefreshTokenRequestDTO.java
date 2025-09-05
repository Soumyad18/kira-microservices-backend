package com.example.kira.authservice.data.dto;

public class RefreshTokenRequestDTO {
    private String refreshToken;

    // Default constructor
    public RefreshTokenRequestDTO() {}

    // Getters and setters
    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}