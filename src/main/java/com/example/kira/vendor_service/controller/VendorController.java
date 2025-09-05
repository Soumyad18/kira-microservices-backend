package com.example.kira.vendor_service.controller;

import com.example.kira.vendor_service.data.dto.VendorPageRequest;
import com.example.kira.vendor_service.data.dto.VendorPageResponse;
import com.example.kira.vendor_service.data.dto.VendorProfileUpdateRequest;
import com.example.kira.vendor_service.data.dto.VendorResponse;
import com.example.kira.vendor_service.service.IvendorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.awt.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/vendor")
@Tag(name = "Vendor Management", description = "APIs for managing vendor registrations and profiles")
public class VendorController {

    private final IvendorService vendorService;

    public VendorController(IvendorService vendorService) {
        this.vendorService = vendorService;
    }

    @PostMapping("/register-vendor-profile")
    @Operation(
            summary = "Complete vendor registration",
            description = "Complete vendor registration process for authenticated users with VENDOR role. " +
                    "Requires valid JWT token from authentication service.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Vendor registration completed successfully",
                    content = @Content(schema = @Schema(implementation = VendorResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid operation or validation error"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access - Invalid or missing token"),
            @ApiResponse(responseCode = "403", description = "Forbidden - User doesn't have VENDOR role"),
            @ApiResponse(responseCode = "409", description = "Vendor profile or GST number already exists"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<VendorResponse> completeVendorRegistration(
            @Parameter(description = "JWT token in format: 'Bearer {token}'", required = true,
                    example = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
            @RequestHeader("Authorization") String authorizationHeader,

            @Parameter(description = "Vendor registration details", required = true)
            @Valid @RequestBody VendorProfileUpdateRequest request) {

        // Validate Authorization header format
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Invalid Authorization header format. Expected: Bearer {token}");
        }

        VendorResponse response = vendorService.completeVendorRegistration(authorizationHeader, request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PatchMapping("/updateVendorDetails/{vendorId}")
    @Operation(
            summary = "Update vendor details",
            description = "Update existing vendor profile information. Admin authorization required."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vendor updated successfully",
                    content = @Content(schema = @Schema(implementation = VendorResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin authorization required"),
            @ApiResponse(responseCode = "404", description = "Vendor not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<VendorResponse> updateVendorDetails(
            @Parameter(description = "Vendor ID", example = "550e8400-e29b-41d4-a716-446655440000", required = true)
            @PathVariable String vendorId,

            @Parameter(description = "Vendor update details", required = true)
            @Valid @RequestBody VendorProfileUpdateRequest request) {

        VendorResponse response = vendorService.updateVendorDetails(vendorId, request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/getAllVendors")
    @Operation(
            summary = "Get all vendors with pagination",
            description = "Retrieve paginated list of vendors with optional search and filtering. Admin authorization required."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vendors retrieved successfully",
                    content = @Content(schema = @Schema(implementation = VendorPageResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid pagination parameters"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin authorization required"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<VendorPageResponse> getAllVendors(
            @Parameter(description = "Page number (0-based)", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Number of items per page", example = "10")
            @RequestParam(defaultValue = "10") int size,

            @Parameter(description = "Sort by field", example = "firstName")
            @RequestParam(defaultValue = "firstName") String sortBy,

            @Parameter(description = "Sort direction", example = "ASC", schema = @Schema(allowableValues = {"ASC", "DESC"}))
            @RequestParam(defaultValue = "ASC") String direction,

            @Parameter(description = "Search term to filter vendors")
            @RequestParam(defaultValue = "") String search) {

        VendorPageRequest pageRequest = new VendorPageRequest();
        pageRequest.setPage(page);
        pageRequest.setSize(size);
        pageRequest.setSortBy(sortBy);
        pageRequest.setDirection(Sort.Direction.fromString(direction));
        pageRequest.setSearch(search);

        VendorPageResponse response = vendorService.getAllVendorsDetails(pageRequest);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/vendorById/{vendorId}")
    @Operation(
            summary = "Get vendor by ID",
            description = "Retrieve detailed information for a specific vendor. Admin authorization required."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vendor found successfully",
                    content = @Content(schema = @Schema(implementation = VendorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin authorization required"),
            @ApiResponse(responseCode = "404", description = "Vendor not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<VendorResponse> getVendorById(
            @Parameter(description = "Vendor ID", example = "550e8400-e29b-41d4-a716-446655440000", required = true)
            @PathVariable String vendorId) {

        VendorResponse vendorDetails = vendorService.getVendorById(vendorId);
        return new ResponseEntity<>(vendorDetails, HttpStatus.OK);
    }

    @GetMapping("/getVendorsByStatus")
    @Operation(
            summary = "Get vendors by status",
            description = "Retrieve vendors filtered by status (PENDING, ACTIVE, INACTIVE). Admin authorization required."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vendors retrieved successfully",
                    content = @Content(schema = @Schema(implementation = VendorResponse[].class))),
            @ApiResponse(responseCode = "400", description = "Invalid status value"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin authorization required"),
            @ApiResponse(responseCode = "404", description = "No vendors found with specified status"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<VendorResponse>> getAllVendorsByStatus(
            @Parameter(description = "Vendor status", example = "PENDING",
                    schema = @Schema(allowableValues = {"PENDING", "APPROVE", "REJECT"}),
                    required = true)
            @RequestParam String status) {

        List<VendorResponse> vendorByStatus = vendorService.getVendorByStatus(status);
        return new ResponseEntity<>(vendorByStatus, HttpStatus.OK);
    }

    @PatchMapping("/activateVendor")
    @Operation(
            summary = "update vendor status",
            description = "update the vendor status from pending to active and active to inactive vice versa "


    )
    public ResponseEntity<VendorResponse> updateVendorStatus(@RequestParam String vendorId, @RequestParam String vendorStatus){
        VendorResponse vendorResponse = vendorService.updateVendorStatus(vendorId, vendorStatus);

        return  new ResponseEntity<>(vendorResponse,HttpStatus.OK);
    }
}