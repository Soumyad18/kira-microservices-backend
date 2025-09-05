package com.example.kira.vendor_service.service.impl;

import com.example.kira.vendor_service.advice.exception.*;
import com.example.kira.vendor_service.data.dao.IVendorDAO;
import com.example.kira.vendor_service.data.db.model.VendorDetails;
import com.example.kira.vendor_service.data.dto.VendorPageRequest;
import com.example.kira.vendor_service.data.dto.VendorPageResponse;
import com.example.kira.vendor_service.data.dto.VendorProfileUpdateRequest;
import com.example.kira.vendor_service.data.dto.VendorResponse;
import com.example.kira.vendor_service.feign.AuthServiceClient;
import com.example.kira.vendor_service.feign.AuthUserResponse;
import com.example.kira.vendor_service.feign.INotificationServiceClient;
import com.example.kira.vendor_service.service.IvendorService;

import com.example.kira.vendor_service.util.JwtUtil;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;


import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;

import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;


import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.*;

import java.util.stream.Collectors;

@Service
public class VendorServiceImpl implements IvendorService {


    private static final Logger logger = LoggerFactory.getLogger(VendorServiceImpl.class);
    private static final String VENDOR_SERVICE = "vendorService";

    private final JwtUtil jwtUtil;
    private final IVendorDAO vendorDAO;
    private final AuthServiceClient authServiceClient;
    private final INotificationServiceClient notificationServiceClient;

    public VendorServiceImpl(@Autowired JwtUtil jwtUtil, @Autowired IVendorDAO vendorDAO, @Autowired AuthServiceClient authServiceClient,
                             @Autowired INotificationServiceClient notificationServiceClient) {
        this.jwtUtil = jwtUtil;
        this.vendorDAO = vendorDAO;
        this.authServiceClient = authServiceClient;
        this.notificationServiceClient = notificationServiceClient;
    }

    @Value("${admin.userId}")
    private String adminUserId;
    @Override
    @Transactional
    @CircuitBreaker(name = VENDOR_SERVICE, fallbackMethod = "completeVendorRegistrationFallback")
    @Retry(name = VENDOR_SERVICE)
    @Operation(
            summary = "Complete vendor registration",
            description = "Complete vendor registration process for authenticated users with VENDOR role"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vendor registration completed successfully",
                    content = @Content(schema = @Schema(implementation = VendorResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid operation or validation error"),
            @ApiResponse(responseCode = "409", description = "Vendor profile or GST number already exists"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public VendorResponse completeVendorRegistration(String authorizationHeader, VendorProfileUpdateRequest request) {
        logger.info("Starting vendor registration for request: {}", request);

        try {
            logger.debug("Validating authentication token locally");

            // 1. Extract and validate token locally
            if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
                throw new AuthenticationException("Invalid Authorization header format");
            }

            String token = authorizationHeader.substring(7);

            // 2. Validate token locally
            if (!jwtUtil.validateToken(token)) {
                throw new AuthenticationException("Invalid or expired token");
            }

            // 3. Extract user details from token
            UUID authUserId = UUID.fromString(jwtUtil.extractUserId(token));
            String email = jwtUtil.extractUsername(token);
            Object roleObject = jwtUtil.extractRole(token);

            // DEBUG: Log role object details
            logger.debug("Role object type: {}", roleObject != null ? roleObject.getClass().getName() : "null");
            logger.debug("Role object value: {}", roleObject);

            // 4. Extract role name from the role object
            String roleName = extractRoleName(roleObject);
            logger.debug("Extracted role name: {}", roleName);

            // 5. Validate user role
            if (!"VENDOR".equalsIgnoreCase(roleName)) {
                logger.warn("User with role '{}' attempted vendor registration", roleName);
                throw new InValidOperationException("Only users with VENDOR role can complete vendor registration");
            }

            logger.debug("Checking for existing vendor profile for user: {}", authUserId);
            Optional<VendorDetails> existingVendorOpt = vendorDAO.findByAuthUserId(authUserId);
            if (existingVendorOpt.isPresent()) {
                logger.error("Vendor profile already exists for user: {}", authUserId);
                throw new DataFoundException("Vendor profile already exists for this user");
            }

            VendorDetails newVendor = new VendorDetails();
            BeanUtils.copyProperties(request, newVendor);
//
//            newVendor.setVendorId(UUID.randomUUID().toString());
            newVendor.setVendorId(authUserId.toString()); // Use authUserId as vendorId

            newVendor.setAuthUserId(authUserId);
            newVendor.setEmailId(email);// Use email from token
            newVendor.setUpdatedAt(LocalDateTime.now());
            newVendor.setStatus("PENDING");

            if (request.getGstNumber() != null) {
                logger.debug("Checking GST number uniqueness: {}", request.getGstNumber());
                Optional<VendorDetails> vendorByGst = vendorDAO.findByGstNumber(request.getGstNumber());
                if (vendorByGst.isPresent()) {
                    logger.error("GST number already registered: {}", request.getGstNumber());
                    throw new DataFoundException("GST number already registered: " + request.getGstNumber());
                }
            }

            logger.info("Saving new vendor with ID: {}", newVendor.getVendorId());
            VendorDetails savedVendor = vendorDAO.save(newVendor);

//            logger.debug("Sending admin notification for vendor: {}", savedVendor.getVendorId());
//            sendAdminNotification(savedVendor);

            logger.info("Vendor registration completed successfully for vendor ID: {}", savedVendor.getVendorId());
            return mapToVendorResponse(savedVendor);

        } catch (AuthenticationException | InValidOperationException | DataFoundException e) {
            // Re-throw known business exceptions
            throw e;
        } catch (Exception e) {
            logger.error("Unexpected error during vendor registration: {}", e.getMessage(), e);
            throw new RuntimeException("Unexpected error during vendor registration: " + e.getMessage(), e);
        }
    }

    /**
     * Helper method to extract role name from various role object types
     */
    private String extractRoleName(Object roleObject) {
        if (roleObject == null) {
            throw new AuthenticationException("No role information found in token");
        }

        logger.debug("Extracting role name from: {}", roleObject);

        // Handle List of roles (array from JWT)
        if (roleObject instanceof List) {
            List<?> rolesList = (List<?>) roleObject;
            if (!rolesList.isEmpty()) {
                Object firstRole = rolesList.get(0);
                logger.debug("First role in list: {}", firstRole);
                return firstRole.toString(); // Return "VENDOR"
            }
        }

        // Handle String role
        if (roleObject instanceof String) {
            return (String) roleObject;
        }

        // Handle other cases
        String roleString = roleObject.toString();
        if (roleString.contains("VENDOR")) {
            return "VENDOR";
        }

        throw new AuthenticationException("Could not extract valid role from: " + roleObject);
    }
    // Fallback method

    @Override
    @Operation(
            summary = "Update vendor details",
            description = "Update vendor profile information"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vendor details updated successfully",
                    content = @Content(schema = @Schema(implementation = VendorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Vendor not found"),
            @ApiResponse(responseCode = "400", description = "No valid fields provided for update"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public VendorResponse updateVendorDetails(String vendorId, VendorProfileUpdateRequest profileUpdateRequest) {
        logger.info("Updating vendor details for vendor ID: {}", vendorId);

        try {
            logger.debug("Finding vendor with ID: {}", vendorId);
            VendorDetails vendorFound = vendorDAO.findByVendorId(vendorId)
                    .orElseThrow(() -> {
                        logger.error("Vendor not found with ID: {}", vendorId);
                        return new DataNotFoundException("Vendor not found with id: " + vendorId);
                    });

            boolean isUpdated = false;
            List<String> attemptedInvalidFields = new ArrayList<>();
            logger.debug("Checking fields for update");


            if (profileUpdateRequest.getMobileNumber() != null &&
                    !profileUpdateRequest.getMobileNumber().equals(vendorFound.getMobileNumber())) {
                logger.debug("Updating mobile number for vendor: {}", vendorId);
                vendorFound.setMobileNumber(profileUpdateRequest.getMobileNumber());
                isUpdated = true;
            }

            if (profileUpdateRequest.getEmailId() != null &&
                    !profileUpdateRequest.getEmailId().equals(vendorFound.getEmailId())) {
                logger.debug("Updating email for vendor: {}", vendorId);
                vendorFound.setEmailId(profileUpdateRequest.getEmailId());
                isUpdated = true;
            }


            // Check for non-allowed fields that have values
            if (profileUpdateRequest.getFirstName() != null) {
                attemptedInvalidFields.add("firstName");
            }
            if (profileUpdateRequest.getBusinessName() != null) {
                attemptedInvalidFields.add("businessName");
            }
            if (profileUpdateRequest.getStatus() != null) {
                attemptedInvalidFields.add("status");
            }
            if (profileUpdateRequest.getAddress() != null) {
                attemptedInvalidFields.add("address");
            }
            if (profileUpdateRequest.getGstNumber() != null) {
                attemptedInvalidFields.add("gstNumber");
            }
            if (profileUpdateRequest.getPassword() != null) {
                attemptedInvalidFields.add("password");
            }

            if (!isUpdated) {
                if (!attemptedInvalidFields.isEmpty()) {
                    String invalidFields = String.join(", ", attemptedInvalidFields);
                    logger.warn("Attempted to update non-allowed fields: {} for vendor: {}", invalidFields, vendorId);
                    throw new InValidOperationException("Fields not allowed for update: " + invalidFields + ". Only mobileNumber and emailId can be updated.");
                } else {
                    logger.warn("No valid fields provided for update for vendor: {}", vendorId);
                    throw new InValidOperationException("No valid fields provided for update. Only mobileNumber and emailId can be updated.");
                }
            }

            logger.info("Updating vendor in database: {}", vendorId);
            VendorDetails updatedVendor = vendorDAO.update(vendorFound);

            VendorResponse response = new VendorResponse();
            BeanUtils.copyProperties(updatedVendor, response);

            logger.info("Vendor details updated successfully for vendor ID: {}", vendorId);
            return response;

        } catch (Exception e) {
            logger.error("Error updating vendor details for vendor ID {}: {}", vendorId, e.getMessage(), e);
            throw e;
        }
    }

    @Override
    @Operation(
            summary = "Get all vendors with pagination",
            description = "Retrieve paginated list of vendors with optional search"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vendors retrieved successfully",
                    content = @Content(schema = @Schema(implementation = VendorPageResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public VendorPageResponse getAllVendorsDetails(VendorPageRequest pageRequest) {
        logger.info("Retrieving all vendors with pagination: {}", pageRequest);

        try {
            Pageable pageable = PageRequest.of(pageRequest.getPage(),
                    pageRequest.getSize(),
                    Sort.by(pageRequest.getDirection(), pageRequest.getSortBy())
            );

            Page<VendorDetails> vendorPage;
            if(StringUtils.hasText(pageRequest.getSearch())){
                logger.debug("Searching vendors with query: {}", pageRequest.getSearch());
                vendorPage = vendorDAO.searchVendors(pageRequest.getSearch(), pageable);
            } else {
                logger.debug("Retrieving all vendors without search");
                vendorPage = vendorDAO.findAll(pageable);
            }

            List<VendorResponse> vendorResponses = vendorPage.getContent().stream()
                    .map(this::convertToResponse)
                    .collect(Collectors.toList());

            logger.info("Retrieved {} vendors out of {} total", vendorPage.getNumberOfElements(), vendorPage.getTotalElements());
            return new VendorPageResponse(vendorResponses,
                    vendorPage.getNumber(),
                    vendorPage.getTotalPages(),
                    vendorPage.getTotalElements(),
                    vendorPage.getSize(),
                    vendorPage.hasNext(),
                    vendorPage.hasPrevious());

        } catch (Exception e) {
            logger.error("Error retrieving vendors: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override
    @Operation(
            summary = "Get vendor by ID",
            description = "Retrieve vendor details by vendor ID"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vendor found successfully",
                    content = @Content(schema = @Schema(implementation = VendorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Vendor not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public VendorResponse getVendorById(String vendorId) {
        logger.info("Retrieving vendor by ID: {}", vendorId);

        try {
            VendorDetails vendorDetails = vendorDAO.findByVendorId(vendorId)
                    .orElseThrow(() -> {
                        logger.error("Vendor not found with ID: {}", vendorId);
                        return new DataNotFoundException("Vendor not found with id: " + vendorId);
                    });

            VendorResponse vendorResponse = new VendorResponse();
            BeanUtils.copyProperties(vendorDetails, vendorResponse);

            logger.info("Vendor retrieved successfully: {}", vendorId);
            return vendorResponse;

        } catch (Exception e) {
            logger.error("Error retrieving vendor by ID {}: {}", vendorId, e.getMessage(), e);
            throw e;
        }
    }

    @Override
    @Operation(
            summary = "Get vendors by status",
            description = "Retrieve vendors filtered by status (PENDING, APPROVE, REJECT)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vendors retrieved successfully",
                    content = @Content(schema = @Schema(implementation = VendorResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid status value"),
            @ApiResponse(responseCode = "404", description = "No vendors found with specified status"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public List<VendorResponse> getVendorByStatus(String status) {
        logger.info("Retrieving vendors by status: {}", status);

        try {
            String upperCaseStatus = status.toUpperCase();
            if (!Arrays.asList("PENDING", "APPROVE", "REJECT").contains(upperCaseStatus)) {
                logger.warn("Invalid status value provided: {}", status);
                throw new InValidOperationException("Invalid status value. Allowed values: PENDING, APPROVE, REJECT");
            }

            logger.debug("Finding vendors with status: {}", upperCaseStatus);
            List<VendorDetails> vendorsByStatus = vendorDAO.findByStatus(upperCaseStatus);
            if(vendorsByStatus.isEmpty()){
                logger.warn("No vendors found with status: {}", upperCaseStatus);
                throw new DataNotFoundException("No vendors with status: " + upperCaseStatus);
            }

            logger.info("Found {} vendors with status: {}", vendorsByStatus.size(), upperCaseStatus);
            return vendorsByStatus.stream()
                    .map(this::convertToResponse)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            logger.error("Error retrieving vendors by status {}: {}", status, e.getMessage(), e);
            throw e;
        }
    }


    public VendorResponse completeVendorRegistrationFallback(String authorizationHeader, VendorProfileUpdateRequest request, Throwable t) {
        logger.error("Fallback method triggered for vendor registration due to: {}", t.getMessage(), t);

        // Check what type of exception caused the fallback
        if (t instanceof AuthenticationException || t instanceof InValidOperationException || t instanceof DataFoundException) {
            // Re-throw business exceptions - these should not trigger fallback
            throw (RuntimeException) t;
        } else if (t instanceof FeignException) {
            // This shouldn't happen anymore since we removed Feign client, but keep for safety
            throw new ServiceUnavailableException("Authentication service is temporarily unavailable. Please try again later.");
        } else {
            // For other exceptions (database issues, etc.)
            throw new ServiceUnavailableException("Vendor registration service is temporarily unavailable. Please try again later.");
        }
    }
    // Helper methods
    private VendorResponse mapToVendorResponse(VendorDetails vendor) {
        VendorResponse response = new VendorResponse();
        BeanUtils.copyProperties(vendor, response);
        // Make sure vendorId is explicitly set if needed
        response.setVendorId(vendor.getVendorId());
        return response;
    }
    private VendorResponse convertToResponse(VendorDetails vendor) {
        VendorResponse response = new VendorResponse();
        BeanUtils.copyProperties(vendor, response);
        return response;
    }

    @CircuitBreaker(name = "notificationService", fallbackMethod = "notificationFallback")
    @Retry(name = "notificationService")
    private void sendAdminNotification(VendorDetails vendor) {
        try {
            logger.debug("Sending admin notification for vendor: {}", vendor.getVendorId());

            Map<String, Object> notificationRequest = Map.of(
                    "eventType", "ADMIN_APPROVAL_REQUIRED",
                    "recipientId", adminUserId,
                    "role", "ADMIN",
                    "channels", java.util.Set.of("EMAIL"),
                    "payload", Map.of(
                            "vendorId", vendor.getVendorId(),
                            "businessName", vendor.getBusinessName(),
                            "contactPerson", vendor.getFirstName(),
                            "actionUrl", "/admin/vendors/" + vendor.getVendorId() + "/review"
                    )
            );

            notificationServiceClient.sendNotification(notificationRequest);
            logger.info("Admin notification sent successfully for vendor: {}", vendor.getVendorId());

        } catch (Exception e) {
            logger.error("Notification failed for vendor {}: {}", vendor.getVendorId(), e.getMessage(), e);
            throw new RuntimeException("Failed to send admin notification", e);
        }
    }

    private void notificationFallback(VendorDetails vendor, Throwable t) {
        logger.warn("Notification fallback triggered for vendor {}. Notification will be retried later.", vendor.getVendorId());
        // You might want to queue the notification for retry or log it for manual processing
    }

    @Override
    public VendorResponse updateVendorStatus(String vendorId, String vendorStatus) {

        try {
            VendorDetails vendorDetails = vendorDAO.findByVendorId(vendorId)
                    .orElseThrow(() -> new DataNotFoundException("vendor Not found"));

            if (vendorDetails.getStatus().equals("ACTIVE")) {
                throw new InvalidVendorStatusException("vendor status already in active");
            }
            if(vendorDetails.getStatus().equalsIgnoreCase("pending") && vendorStatus.equalsIgnoreCase("pending")){
                throw new InvalidVendorStatusException("vendor status already is pending");
            }

            if ((vendorDetails.getStatus().equalsIgnoreCase("ACTIVE") || vendorDetails.getStatus().equalsIgnoreCase("INACTIVE")) &&
                    vendorStatus.equalsIgnoreCase("PENDING")) {
                throw new InvalidVendorStatusException("Cannot change vendor status from " +
                        vendorDetails.getStatus() + " to " + vendorStatus);
            }


            vendorDetails.setStatus(vendorStatus); // use passed status here or keep "ACTIVE"
            VendorDetails save = vendorDAO.save(vendorDetails);

            VendorResponse vendorResponse = new VendorResponse();
            BeanUtils.copyProperties(save, vendorResponse);  // copy from saved entity

            return vendorResponse;

        } catch (DataNotFoundException | InvalidVendorStatusException exception) {
            logger.error("Failed to update vendor status: {}", exception.getMessage());
            throw exception;
        }
    }


}
