package com.example.kira.authservice.service;

import com.example.kira.authservice.data.db.model.UserInfo;
import com.example.kira.authservice.data.db.repository.IUserRepository;
import com.example.kira.authservice.data.dto.LoginRequestDTO;
import com.example.kira.authservice.data.dto.LoginResponseDTO;
import com.example.kira.authservice.util.JwtTokenUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final AuthenticationManager authenticationManager;
    private final JwtTokenUtil jwtTokenUtil;
    private final IUserRepository IUserRepository;
    private final ActivationService activationService;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtTokenUtil jwtTokenUtil,
                       IUserRepository IUserRepository,
                       ActivationService activationService) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenUtil = jwtTokenUtil;
        this.IUserRepository = IUserRepository;
        this.activationService = activationService;
    }

    public LoginResponseDTO login(LoginRequestDTO loginRequest) {
        try {
            logger.debug("Attempting login for email: {}", loginRequest.getEmail());

            // First, check if user exists and is active
            UserInfo user = IUserRepository.findByEmail(loginRequest.getEmail())
                    .orElseThrow(() -> {
                        logger.error("User not found: {}", loginRequest.getEmail());
                        return new RuntimeException("Invalid email or password");
                    });

            // Check if user is active
            if (!user.getIsActive()) {
                logger.warn("Login attempt for inactive user: {}", loginRequest.getEmail());
                throw new RuntimeException("User account is not active. Please activate your account first.");
            }

            // Authenticate user credentials
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(),
                            loginRequest.getPassword()));

            SecurityContextHolder.getContext().setAuthentication(authentication);
            logger.debug("Authentication successful for email: {}", loginRequest.getEmail());

            // Extract roles from authorities
            List<String> roles = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toList());

            logger.debug("User roles: {}", roles);

            // Generate JWT token with all user information included
            String token = jwtTokenUtil.generateToken(
                    user.getEmail(),
                    user.getId().toString(),
                    roles);

            logger.debug("JWT token generated successfully for user: {}", user.getEmail());

            // Return only the token and type
            return new LoginResponseDTO(token, "Bearer");

        } catch (BadCredentialsException e) {
            logger.warn("Invalid credentials for email: {}", loginRequest.getEmail());
            throw new RuntimeException("Invalid email or password", e);
        } catch (Exception e) {
            logger.error("Login failed for email: {}", loginRequest.getEmail(), e);
            throw new RuntimeException("Authentication failed: " + e.getMessage(), e);
        }
    }
}