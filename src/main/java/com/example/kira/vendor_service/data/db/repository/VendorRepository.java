package com.example.kira.vendor_service.data.db.repository;

import com.example.kira.vendor_service.data.db.model.VendorDetails;

import org.springframework.data.domain.Page;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VendorRepository extends JpaRepository<VendorDetails, String> {

    @Query("SELECT v FROM VendorDetails v WHERE v.vendorId = :vendorId")
    Optional<VendorDetails> findByVendorId(@Param("vendorId") String vendorId);

    Optional<VendorDetails> findByAuthUserId(UUID authUserId);
    Optional<VendorDetails> findByGstNumber(String gstNumber);
    List<VendorDetails> findByStatus(String status);

    @Query("SELECT v FROM VendorDetails v WHERE " +
            "LOWER(v.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(v.businessName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(v.gstNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(v.emailId) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(v.status) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "v.vendorId LIKE CONCAT('%', :search, '%') OR " + // ✅ Simplified
            "CAST(v.mobileNumber AS string) LIKE CONCAT('%', :search, '%')")
    Page<VendorDetails> searchVendors(@Param("search") String search, Pageable pageable);
}
