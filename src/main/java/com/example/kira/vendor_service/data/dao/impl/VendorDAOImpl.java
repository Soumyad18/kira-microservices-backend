package com.example.kira.vendor_service.data.dao.impl;

import com.example.kira.vendor_service.data.dao.IVendorDAO;
import com.example.kira.vendor_service.data.db.model.VendorDetails;
import com.example.kira.vendor_service.data.db.repository.VendorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Repository
public class VendorDAOImpl implements IVendorDAO {
    private final VendorRepository vendorRepository;

    public VendorDAOImpl(@Autowired VendorRepository vendorRepository) {
        this.vendorRepository = vendorRepository;
    }

    @Override
    public VendorDetails save(VendorDetails vendor) {
        return vendorRepository.save(vendor);
    }

    @Override
    public Optional<VendorDetails> findByVendorId(String vendorId) {
        return vendorRepository.findByVendorId(vendorId);
    }



    @Override
    public Optional<VendorDetails> findByAuthUserId(UUID authUserId) {
        return vendorRepository.findByAuthUserId(authUserId);
    }

    @Override
    public Optional<VendorDetails> findByGstNumber(String gstNumber) {
        return vendorRepository.findByGstNumber(gstNumber);
    }

    @Override
    public List<VendorDetails> findByStatus(String status) {
        return vendorRepository.findByStatus(status);
    }

    @Override
    public Page<VendorDetails> findAll(Pageable pageable) {
        return vendorRepository.findAll(pageable);
    }

    @Override
    public Page<VendorDetails> searchVendors(String search, Pageable pageable) {
        return vendorRepository.searchVendors(search, pageable);
    }

    @Override
    public VendorDetails update(VendorDetails vendor) {
        return vendorRepository.save(vendor); // JPA save handles both insert and update
    }

    @Override
    public void deleteByVendorId(String vendorId) {
        vendorRepository.findByVendorId(vendorId).ifPresent(vendorRepository::delete);
    }

    @Override
    public boolean existsByVendorId(String vendorId) {
        return vendorRepository.findByVendorId(vendorId).isPresent();
    }
}
