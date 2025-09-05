package com.example.kira.catalogservice.feign;

import com.example.kira.catalogservice.data.dto.response.product.ProductDto;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * Feign client for Product Service REST API.
 */

@FeignClient(name = "productservice", url = "${app.services.productservice.url}")
public interface ProductClient {
    @GetMapping("/api/products")
    @CircuitBreaker(name = "productService", fallbackMethod = "fallbackGetAllProducts")
    @Retry(name = "productService")
    @RateLimiter(name = "productService")
    Page<ProductDto> getAllProducts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String categoryName,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            Pageable pageable
    );

    default Page<ProductDto> fallbackGetAllProducts(String search,
                                                    String categoryName,
                                                    String brand,
                                                    Double minPrice,
                                                    Double maxPrice,
                                                    Pageable pageable,
                                                    Throwable t) {
        return Page.empty();
    }

    @GetMapping("/actuator/health")
    Map<String, Object> healthCheck();
}
