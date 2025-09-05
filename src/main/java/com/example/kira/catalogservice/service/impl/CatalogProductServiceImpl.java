package com.example.kira.catalogservice.service.impl;

import com.example.kira.catalogservice.data.dto.response.product.ProductDto;
import com.example.kira.catalogservice.feign.ProductClient;
import com.example.kira.catalogservice.service.ICatalogProductService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

/**
 * Implementation of ICatalogProductService interface.
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class CatalogProductServiceImpl implements ICatalogProductService {
    private final ProductClient productClient;
    private static final String PRODUCT_SERVICE = "productService";

    @Override
    @Cacheable(value = "products", key = "{#search, #categoryName, #brand, #minPrice, #maxPrice, #pageable.pageNumber, #pageable.pageSize, #pageable.sort}")
    @CircuitBreaker(name = PRODUCT_SERVICE, fallbackMethod = "getProductsFallback")
    @Retry(name = PRODUCT_SERVICE)
    @RateLimiter(name = PRODUCT_SERVICE)
    public Page<ProductDto> getAllProductsFromProductService(String search,
                                                             String categoryName,
                                                             String brand,
                                                             Double minPrice,
                                                             Double maxPrice,
                                                             Pageable pageable) {
        log.debug("Fetching products : search={}, category={}, brand={}, minPrice={}, maxPrice={}",
                search, categoryName, brand, minPrice, maxPrice);
        return productClient.getAllProducts(search, categoryName, brand, minPrice, maxPrice, pageable);
    }

    public Page<ProductDto> getProductsFallback(String search,
                                                String categoryName,
                                                String brand,
                                                Double minPrice,
                                                Double maxPrice,
                                                Pageable pageable,
                                                Throwable t) {
        log.error("Fallback for product fetch called due to : ", t);
        return Page.empty();
    }
}



