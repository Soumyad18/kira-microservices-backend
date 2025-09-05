package com.example.kira.vendor_service.data.dao;

import com.example.kira.vendor_service.data.db.model.VendorDetails;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface IVendorDAO {
    VendorDetails save(VendorDetails vendor);

    // Read
    Optional<VendorDetails> findByVendorId(String vendorId);
    Optional<VendorDetails> findByAuthUserId(UUID authUserId);
    Optional<VendorDetails> findByGstNumber(String gstNumber);
    List<VendorDetails> findByStatus(String status);
    Page<VendorDetails> findAll(Pageable pageable);
    Page<VendorDetails> searchVendors(String search, Pageable pageable);

    // Update
    VendorDetails update(VendorDetails vendor);

    // Delete
    void deleteByVendorId(String vendorId);
    boolean existsByVendorId(String vendorId);
}
