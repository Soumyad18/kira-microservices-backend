package com.example.kira.vendor_service.data.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VendorResponse {
    private String vendorId;
    private String firstName;
    private String businessName;
    private String gstNumber;
    private String emailId; // This will come from the Auth service via the token
    private Long mobileNumber;
    private String status;
    private String address;
    private UUID authUserId; // The ID from the auth service, linking the two profiles


}
