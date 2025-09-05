package com.example.kira.vendor_service.data.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.UUID;

@Data
public class VendorProfileUpdateRequest {

    private UUID vendorId;

    @NotBlank(message = "First name is mandatory")
    @Size(max = 100, message = "First name must be less than 100 characters")
    private String firstName;

    @NotBlank(message = "Business name is mandatory")
    @Size(max = 255, message = "Business name must be less than 255 characters")
    private String businessName;

    @NotBlank(message = "GST number is mandatory")
    private String gstNumber;

    @NotNull(message = "Mobile number is mandatory")
    private Long mobileNumber;

    @NotNull(message = "email is mandatory")
    @Email
    private String emailId;


    private String password;

    private String address;

    private String status;

}
