package com.example.kira.authservice.data.dto;

public class LoginResponseDTO {
    private String token;
    private String type;

    public LoginResponseDTO() {
        this.type = "Bearer";
    }

    public LoginResponseDTO(String token, String type) {
        this.token = token;
        this.type = type;
    }

    // Getters and setters
    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}