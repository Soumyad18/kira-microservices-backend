package com.example.kira.catalogservice.data.dto.response.product;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Product attributes DTO
 */

@Data
@NoArgsConstructor @AllArgsConstructor
@Builder
@Schema(description = "Attributes of a product")
public class Attributes {
    @Schema(description = "Product color")
    private String color;

    @Schema(description = "Product size")
    private String size;

    @Schema(description = "Stock count")
    private int stock;

    @Schema(description = "Brand name")
    private String brand;
}
