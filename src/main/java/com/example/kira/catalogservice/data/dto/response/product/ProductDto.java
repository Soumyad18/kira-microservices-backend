package com.example.kira.catalogservice.data.dto.response.product;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.List;

/**
 * Product DTO from Product Service
 */

@Data
@NoArgsConstructor @AllArgsConstructor
@Builder
@Schema(description = "Product DTO")
public class ProductDto {
    @Schema(description = "Product ID")
    private String productId;

    @Schema(description = "Product name")
    private String name;

    @Schema(description = "Product price")
    private double price;

    @Schema(description = "Vendor ID")
    private String vendorId;

    @Schema(description = "Category ID")
    private String categoryId;

    @Schema(description = "Description")
    private String description;

    @Schema(description = "Product attributes")
    private Attributes attributes;

    @Schema(description = "Product images")
    private List<Image> images;
}
