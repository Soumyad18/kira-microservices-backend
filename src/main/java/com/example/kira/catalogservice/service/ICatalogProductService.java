package com.example.kira.catalogservice.service;

import com.example.kira.catalogservice.data.dto.response.product.ProductDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface for catalog product operations.
 */

public interface ICatalogProductService {
    Page<ProductDto> getAllProductsFromProductService(String search,
                                                      String categoryName,
                                                      String brand,
                                                      Double minPrice,
                                                      Double maxPrice,
                                                      Pageable pageable);
}
