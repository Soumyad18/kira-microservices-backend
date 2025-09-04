package com.example.kira.vendor_service.service.impl;

import com.example.kira.vendor_service.advice.exception.InValidOperationException;
import com.example.kira.vendor_service.advice.exception.DataFoundException;
import com.example.kira.vendor_service.advice.exception.DataNotFoundException;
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

import org.springframework.beans.BeanUtils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;


import java.util.*;
import java.util.stream.Collectors;

@Service
public class VendorServiceImpl implements IvendorService {


    private final IVendorDAO vendorDAO;
    private final AuthServiceClient authServiceClient;
    private final INotificationServiceClient notificationServiceClient;

    public VendorServiceImpl(IVendorDAO vendorDAO, AuthServiceClient authServiceClient,
                             INotificationServiceClient notificationServiceClient) {
        this.vendorDAO = vendorDAO;
        this.authServiceClient = authServiceClient;
        this.notificationServiceClient = notificationServiceClient;
    }

    @Value("${admin.userId}")
    private String adminUserId;

    @Override
    public VendorResponse completeVendorRegistration(String authorizationHeader, VendorProfileUpdateRequest request) {
        AuthUserResponse authUserDetails = authServiceClient.validateToken(authorizationHeader);
        UUID authUserId = authUserDetails.getUserId();

        if (!"VENDOR".equals(authUserDetails.getRoleType().getRoleName())) {
            throw new InValidOperationException("Only users with VENDOR role can complete vendor registration");
        }


        Optional<VendorDetails> existingVendorOpt = vendorDAO.findByAuthUserId(authUserId);
        if (existingVendorOpt.isPresent()) {
            throw new DataFoundException("Vendor profile already exists for this user");
        }

        VendorDetails newVendor = new VendorDetails();
        BeanUtils.copyProperties(request, newVendor);

        newVendor.setVendorId(UUID.randomUUID().toString());
        newVendor.setAuthUserId(authUserId);
        newVendor.setEmailId(authUserDetails.getEmail());
        newVendor.setStatus("PENDING");

        if (request.getGstNumber() != null) {

            Optional<VendorDetails> vendorByGst = vendorDAO.findByGstNumber(request.getGstNumber());
            if (vendorByGst.isPresent()) {
                throw new DataFoundException("GST number already registered: " + request.getGstNumber());
            }
        }


        VendorDetails savedVendor = vendorDAO.save(newVendor);
        sendAdminNotification(savedVendor);
        return mapToVendorResponse(savedVendor);
    }

    @Override
    public VendorResponse updateVendorDetails( String vendorId, VendorProfileUpdateRequest profileUpdateRequest) {
        // 1. Validate token and get logged-in user

        VendorDetails vendorFound = vendorDAO.findByVendorId(vendorId)
                .orElseThrow(() -> new DataNotFoundException("Vendor not found with id: " + vendorId));


        boolean isUpdated = false;

        if (profileUpdateRequest.getMobileNumber() != null &&
                !profileUpdateRequest.getMobileNumber().equals(vendorFound.getMobileNumber())) {
            vendorFound.setMobileNumber(profileUpdateRequest.getMobileNumber());
            isUpdated = true;
        }

        if (profileUpdateRequest.getEmailId() != null &&
                !profileUpdateRequest.getEmailId().equals(vendorFound.getEmailId())) {
            vendorFound.setEmailId(profileUpdateRequest.getEmailId());
            isUpdated = true;
        }

        // Remove duplicate mobile number check
        if (profileUpdateRequest.getAddress() != null &&
                !profileUpdateRequest.getAddress().equals(vendorFound.getAddress())) {
            vendorFound.setAddress(profileUpdateRequest.getAddress());
            isUpdated = true;
        }

        if (profileUpdateRequest.getBusinessName() != null &&
                !profileUpdateRequest.getBusinessName().equals(vendorFound.getBusinessName())) {
            vendorFound.setBusinessName(profileUpdateRequest.getBusinessName());
            isUpdated = true;
        }

        if (!isUpdated) {
            throw new InValidOperationException("No valid fields provided for update.");
        }

        VendorDetails updatedVendor = vendorDAO.update(vendorFound);
        VendorResponse response = new VendorResponse();
        BeanUtils.copyProperties(updatedVendor, response);
        return response;
    }

    @Override
    public VendorPageResponse getAllVendorsDetails(VendorPageRequest pageRequest) {
        Pageable pageable = PageRequest.of(pageRequest.getPage(),
                pageRequest.getSize(),
                Sort.by(pageRequest.getDirection(), pageRequest.getSortBy())
        );

        Page<VendorDetails> vendorPage;
        if(StringUtils.hasText(pageRequest.getSearch())){

            vendorPage = vendorDAO.searchVendors(pageRequest.getSearch(), pageable);
        } else {

            vendorPage = vendorDAO.findAll(pageable);
        }

        List<VendorResponse> vendorResponses = vendorPage.getContent().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        return new VendorPageResponse(vendorResponses,
                vendorPage.getNumber(),
                vendorPage.getTotalPages(),
                vendorPage.getTotalElements(),
                vendorPage.getSize(),
                vendorPage.hasNext(),
                vendorPage.hasPrevious());
    }

    @Override
    public VendorResponse getVendorById(String vendorId) {

        VendorDetails vendorDetails = vendorDAO.findByVendorId(vendorId)
                .orElseThrow(() -> new DataNotFoundException("Vendor not found with id: " + vendorId));
        VendorResponse vendorResponse = new VendorResponse();
        BeanUtils.copyProperties(vendorDetails, vendorResponse);
        return vendorResponse;
    }

    @Override
    public List<VendorResponse> getVendorByStatus(String status) {
        if (!Arrays.asList("PENDING", "APPROVE", "REJECT").contains(status.toUpperCase())) {
            throw new InValidOperationException("Invalid status value. Allowed values: PENDING, APPROVE, REJECT");
        }

        List<VendorDetails> vendorsByStatus = vendorDAO.findByStatus(status);
        if(vendorsByStatus.isEmpty()){
            throw new DataNotFoundException("No vendors with status: " + status);
        }

        return vendorsByStatus.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Helper methods remain the same
    private VendorResponse mapToVendorResponse(VendorDetails vendor) {
        VendorResponse response = new VendorResponse();
        BeanUtils.copyProperties(vendor, response);
        return response;
    }

    private VendorResponse convertToResponse(VendorDetails vendor) {
        VendorResponse response = new VendorResponse();
        BeanUtils.copyProperties(vendor, response);
        return response;
    }

    private void sendAdminNotification(VendorDetails vendor) {
        try {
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
        } catch (Exception e) {
            System.err.println("Notification failed: " + e.getMessage());
        }
    }

}
