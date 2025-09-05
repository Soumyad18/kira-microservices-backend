package com.example.kira.vendor_service.data.db.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "vendor_details")
public class VendorDetails extends BaseEntity {
  @Id
//    @GeneratedValue(strategy = GenerationType.UUID)
//    @GenericGenerator(
//            name = "UUID",
//            strategy = "org.hibernate.id.UUIDGenerator"
//    )
//    @Column(name = "id", updatable = false, nullable = false)
  @Column(name = "id", updatable = false, nullable = false)
  private String vendorId=UUID.randomUUID().toString();

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "business_name")
    private String businessName;

    @Column(name = "gst_number", updatable = false, unique = true)
    private String gstNumber;

    @Column(name = "email_id", unique = true)
    private String emailId;

    @Column(name = "mobile_number")
    private Long mobileNumber;

    @Column(name = "password")
    private String password;

    @Column(name = "status")
    private String status;

    @Column(name = "address", updatable = false)
    private String address;


    @Column(name = "auth_user_id")
    private UUID authUserId;


//    @PrePersist
//    public void generateVendorId() {
//        if (vendorId == null) {
//            vendorId = UUID.randomUUID().toString();
//        }
//    }


}