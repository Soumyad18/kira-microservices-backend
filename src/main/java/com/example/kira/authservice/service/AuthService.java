package com.example.kira.authservice.service;

import com.example.kira.authservice.data.db.model.UserInfo;
import com.example.kira.authservice.data.db.repository.IUserRepository;
import com.example.kira.authservice.data.dto.LoginRequestDTO;
import com.example.kira.authservice.data.dto.LoginResponseDTO;
import com.example.kira.authservice.data.dto.UserProfileResponseDTO;
import com.example.kira.authservice.util.JwtTokenUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuthService {

    @Value("${jwt.secret}")
    private String jwtSecret;

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final AuthenticationManager authenticationManager;
    private final JwtTokenUtil jwtTokenUtil;
    private final IUserRepository userRepository;
    private final ActivationService activationService;
    private final TokenBlacklistService tokenBlacklistService;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtTokenUtil jwtTokenUtil,
                       IUserRepository userRepository,
                       ActivationService activationService,
                       TokenBlacklistService tokenBlacklistService) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenUtil = jwtTokenUtil;
        this.userRepository = userRepository;
        this.activationService = activationService;
        this.tokenBlacklistService = tokenBlacklistService;
    }

    public LoginResponseDTO login(LoginRequestDTO loginRequest) {
        try {
            logger.debug("Attempting login for email: {}", loginRequest.getEmail());

            // First, check if user is active
            if (!activationService.isUserActive(loginRequest.getEmail())) {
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

            // Get user from database
            UserInfo user = userRepository.findByEmail(loginRequest.getEmail())
                    .orElseThrow(() -> {
                        logger.error("User not found in database after successful authentication: {}", loginRequest.getEmail());
                        return new RuntimeException("User not found");
                    });

            // Extract roles from authorities
            List<String> roles = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toList());

            logger.debug("User roles: {}", roles);

            // Generate only access token (no refresh token in login response)
            String token = jwtTokenUtil.generateToken(
                    user.getEmail(),
                    user.getId().toString(),
                    roles);

            logger.debug("JWT token generated successfully for user: {}", user.getEmail());

            // Return only the access token and type
            return new LoginResponseDTO(token, "Bearer");

        } catch (BadCredentialsException e) {
            logger.warn("Invalid credentials for email: {}", loginRequest.getEmail());
            throw new RuntimeException("Invalid email or password", e);
        } catch (Exception e) {
            logger.error("Login failed for email: {}", loginRequest.getEmail(), e);

            // Check if it's a token expiration error
            if (e.getMessage().contains("expired") || e.getMessage().contains("JWT expired")) {
                throw new RuntimeException("Token expired. Please use refresh token endpoint.");
            }

            throw new RuntimeException("Authentication failed: " + e.getMessage(), e);
        }
    }

    public UserProfileResponseDTO getUserProfile(String token) {
        Claims claims = validateToken(token);

        // Extract user information from claims
        String userId = claims.getSubject();
        String email = claims.get("email", String.class);
        String firstName = claims.get("firstName", String.class);
        String lastName = claims.get("lastName", String.class);

        // You might want to fetch additional user details from database
        // User user = userRepository.findById(userId).orElseThrow(...);

        return new UserProfileResponseDTO(userId, email, firstName, lastName);
    }

    public void logout(String token) {
        try {
            Claims claims = validateToken(token);

            // Get token expiration time
            Date expiration = claims.getExpiration();
            Instant expiryInstant = expiration.toInstant();

            // Blacklist the token until it expires
            tokenBlacklistService.blacklistToken(token, expiryInstant);

            logger.info("User {} logged out successfully. Token blacklisted until: {}",
                    claims.getSubject(), expiryInstant);

        } catch (ExpiredJwtException e) {
            // If token is already expired, no need to blacklist
            logger.info("User attempted logout with expired token for user: {}", e.getClaims().getSubject());
        } catch (Exception e) {
            logger.error("Logout failed", e);
            throw new RuntimeException("Logout failed: " + e.getMessage());
        }
    }

    private Claims validateToken(String token) {
        // Check if token is blacklisted first
        if (tokenBlacklistService.isTokenBlacklisted(token)) {
            logger.warn("Attempted access with blacklisted token");
            throw new RuntimeException("Token has been invalidated. Please login again.");
        }

        try {
            SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes());
            return Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            logger.warn("JWT token expired: {}", e.getMessage());
            throw new RuntimeException("Token expired. Please use refresh token endpoint.");
        } catch (Exception e) {
            logger.error("Invalid JWT token: {}", e.getMessage());
            throw new RuntimeException("Invalid token: " + e.getMessage());
        }
    }
}