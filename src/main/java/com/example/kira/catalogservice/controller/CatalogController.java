package com.example.kira.catalogservice.controller;

import com.example.kira.catalogservice.data.dto.response.CatalogDto;
import com.example.kira.catalogservice.data.dto.response.product.ProductDto;
import com.example.kira.catalogservice.service.ICatalogProductService;
import com.example.kira.catalogservice.service.ICatalogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for catalog and product management.
 */

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
@Tag(name = "Catalog APIs", description = "Catalog and product management APIs")
public class CatalogController {

    private final ICatalogService catalogService;
    private final ICatalogProductService catalogProductService;

    @Operation(
            summary = "Get all products from Product Service",
            description = "Retrieves all products with optional filtering",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Success"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @GetMapping("/products")
    public ResponseEntity<Page<ProductDto>> getAllProducts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String categoryName,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) @Min(0) Double minPrice,
            @RequestParam(required = false) @Min(0) Double maxPrice,
            @ParameterObject Pageable pageable) {

        Page<ProductDto> products = catalogProductService.getAllProductsFromProductService(
                search, categoryName, brand, minPrice, maxPrice, pageable);
        return ResponseEntity.ok(products);
    }

    @Operation(
            summary = "Get all catalogs (dynamic, cached product data)",
            description = "Retrieves all catalogs with cached product data",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Success"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @GetMapping("/catalogs")
    public ResponseEntity<List<CatalogDto>> getAllCatalog() {
        List<CatalogDto> catalogs = catalogService.getAllCatalog();
        return ResponseEntity.ok(catalogs);
    }

    @Operation(
            summary = "Find catalog by ID",
            description = "Retrieves a catalog by its ID",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Success"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @GetMapping("/catalogs/{id}")
    public ResponseEntity<CatalogDto> findCatalogById(@PathVariable String id) {
        CatalogDto catalog = catalogService.findCatalogById(id);
        return ResponseEntity.ok(catalog);
    }
}
