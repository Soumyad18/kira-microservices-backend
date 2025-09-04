package com.example.kira.vendor_service.controller;

import com.example.kira.vendor_service.data.dto.VendorPageRequest;
import com.example.kira.vendor_service.data.dto.VendorPageResponse;
import com.example.kira.vendor_service.data.dto.VendorProfileUpdateRequest;
import com.example.kira.vendor_service.data.dto.VendorResponse;
import com.example.kira.vendor_service.service.IvendorService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/vendor")
public class VendorController {

    private final IvendorService vendorService;

    public VendorController(IvendorService vendorService) {
        this.vendorService = vendorService;
    }

    @PostMapping("/register-vendor-profile")
    public ResponseEntity<VendorResponse> updateVendorProfile(
            @RequestHeader("Authorization") String authorizationHeader,
            @Valid @RequestBody VendorProfileUpdateRequest request) {

        VendorResponse response = vendorService.completeVendorRegistration(authorizationHeader, request);
        return new ResponseEntity<>(response, HttpStatus.OK); // Use OK for successful updates
    }
    @PatchMapping("/{vendorId}")
    public ResponseEntity<VendorResponse> updateVendorDetails(
            @PathVariable String vendorId, // Change from UUID to String
            @Valid @RequestBody VendorProfileUpdateRequest request) {

        VendorResponse response = vendorService.updateVendorDetails(vendorId, request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    @GetMapping("/getAllVendors")
    public ResponseEntity<VendorPageResponse> getAllVendors(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "firstName") String sortBy,
            @RequestParam(defaultValue = "ASC") String direction,
            @RequestParam(defaultValue = "") String search){
        VendorPageRequest pageRequest= new VendorPageRequest();
        pageRequest.setPage(page);
        pageRequest.setSize(size);
        pageRequest.setSortBy(sortBy);
        pageRequest.setDirection(Sort.Direction.fromString(direction));
        pageRequest.setSearch(search);
        VendorPageResponse response=vendorService.getAllVendorsDetails(pageRequest);

        return new ResponseEntity<>(response,HttpStatus.OK);
    }

    @GetMapping("/vendorById/{id}")
    public ResponseEntity<VendorResponse> getVendorById(@PathVariable String vendorId){
        VendorResponse vendorDetails = vendorService.getVendorById(vendorId);
        return new ResponseEntity<>(vendorDetails,HttpStatus.OK);
    }
    @GetMapping("/getVendorsByStatus")
    public ResponseEntity<List<VendorResponse>> getAllVendorsByStatus(@RequestParam String status){
        List<VendorResponse> vendorByStatus = vendorService.getVendorByStatus(status);
        return new ResponseEntity<>(vendorByStatus,HttpStatus.OK);
    }
}


