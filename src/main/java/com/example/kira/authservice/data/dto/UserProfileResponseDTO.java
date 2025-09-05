package com.example.kira.authservice.data.dto;

public class UserProfileResponseDTO {
    private String userId;
    private String email;


    // Constructors, getters, and setters
    public UserProfileResponseDTO() {}

    public UserProfileResponseDTO(String userId, String email, String firstName, String lastName) {
        this.userId = userId;
        this.email = email;
    }

    // Getters and setters
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

}