package com.example.kira.catalogservice.service;

import com.example.kira.catalogservice.data.dto.response.CatalogDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Service interface for catalog operations.
 */

public interface ICatalogService {
    List<CatalogDto> getAllCatalog();
    CatalogDto findCatalogById(String id);
    Page<CatalogDto> searchCatalogs(String search, Pageable pageable);
}
