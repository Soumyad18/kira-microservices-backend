package com.example.kira.authservice.service;


import com.example.kira.authservice.data.dto.RegisterRequestDTO;
import com.example.kira.authservice.data.dto.UserResponseDTO;

public interface IUserService {
    UserResponseDTO registerUser(RegisterRequestDTO registerRequest);
}