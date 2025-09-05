package com.example.kira.vendor_service.service;

import com.example.kira.vendor_service.VendorServiceApplication;
import com.example.kira.vendor_service.data.db.model.VendorDetails;
import com.example.kira.vendor_service.data.dto.VendorPageRequest;
import com.example.kira.vendor_service.data.dto.VendorPageResponse;
import com.example.kira.vendor_service.data.dto.VendorProfileUpdateRequest;
import com.example.kira.vendor_service.data.dto.VendorResponse;

import java.util.List;
import java.util.UUID;

public interface IvendorService {
    VendorResponse completeVendorRegistration(String authorizationHeader, VendorProfileUpdateRequest request);
    VendorResponse updateVendorDetails(String vendorId,VendorProfileUpdateRequest profileUpdateRequest);


   public VendorPageResponse getAllVendorsDetails(VendorPageRequest pageRequest);
    VendorResponse getVendorById(String id);
    List<VendorResponse> getVendorByStatus(String status);

    VendorResponse updateVendorStatus(String vendorId, String vendorStatus);
}
