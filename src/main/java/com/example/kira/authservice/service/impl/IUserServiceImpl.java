package com.example.kira.authservice.service.impl;

import com.example.kira.authservice.advice.exceptions.RoleNotFoundException;
import com.example.kira.authservice.advice.exceptions.UserAlreadyExistsException;
import com.example.kira.authservice.advice.exceptions.UserRegistrationException;
import com.example.kira.authservice.data.dao.IUserDao;
import com.example.kira.authservice.data.db.model.RoleInfo;
import com.example.kira.authservice.data.db.model.UserInfo;
import com.example.kira.authservice.data.db.repository.IRoleRepository;
import com.example.kira.authservice.data.dto.RegisterRequestDTO;
import com.example.kira.authservice.data.dto.RoleResponseDTO;
import com.example.kira.authservice.data.dto.UserResponseDTO;
import com.example.kira.authservice.service.IUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class IUserServiceImpl implements IUserService {

    private static final Logger logger = LoggerFactory.getLogger(IUserServiceImpl.class);

    private final IUserDao IUserDao;
    private final IRoleRepository IRoleRepository;
    private final PasswordEncoder passwordEncoder;

    public IUserServiceImpl(IUserDao IUserDao, IRoleRepository IRoleRepository,
                            PasswordEncoder passwordEncoder) {
        this.IUserDao = IUserDao;
        this.IRoleRepository = IRoleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public UserResponseDTO registerUser(RegisterRequestDTO registerRequest) {
        try {
            logger.info("Attempting to register user with email: {}", registerRequest.getEmail());

            // Check if user already exists
            if (IUserDao.existsByEmail(registerRequest.getEmail())) {
                logger.warn("User registration failed: Email {} already exists", registerRequest.getEmail());
                throw new UserAlreadyExistsException("User with email " + registerRequest.getEmail() + " already exists");
            }

            // Validate and fetch roles by name
            Set<RoleInfo> roles = validateAndFetchRolesByName(registerRequest.getRoleNames());

            // Create new user
            UserInfo userInfo = new UserInfo();
            userInfo.setEmail(registerRequest.getEmail());
            userInfo.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
            userInfo.setIsActive(false); // Default to false for registration
            userInfo.setRoles(roles);

            // Save user
            UserInfo savedUser = IUserDao.saveUser(userInfo);
            logger.info("User registered successfully with ID: {}", savedUser.getId());

            return convertToUserResponse(savedUser);

        } catch (UserAlreadyExistsException | RoleNotFoundException e) {
            throw e;
        } catch (Exception e) {
            logger.error("User registration failed for email: {}", registerRequest.getEmail(), e);
            throw new UserRegistrationException("Failed to register user: " + e.getMessage(), e);
        }
    }

    private Set<RoleInfo> validateAndFetchRolesByName(Set<String> roleNames) {
        Set<RoleInfo> roles = new HashSet<>();

        for (String roleName : roleNames) {
            RoleInfo role = IRoleRepository.findByRoleName(roleName)
                    .orElseThrow(() -> new RoleNotFoundException("Role not found with name: " + roleName));
            roles.add(role);
        }

        if (roles.isEmpty()) {
            throw new RoleNotFoundException("At least one valid role is required");
        }

        return roles;
    }

    private UserResponseDTO convertToUserResponse(UserInfo userInfo) {
        Set<RoleResponseDTO> roleResponses = userInfo.getRoles().stream()
                .map(role -> new RoleResponseDTO(
                        role.getId(),
                        role.getRoleName(),
                        role.getRoleDescription()
                ))
                .collect(Collectors.toSet());

        return new UserResponseDTO(
                userInfo.getId(),
                userInfo.getEmail(),
                userInfo.getIsActive(),
                roleResponses,
                userInfo.getCreatedAt()
        );
    }
}