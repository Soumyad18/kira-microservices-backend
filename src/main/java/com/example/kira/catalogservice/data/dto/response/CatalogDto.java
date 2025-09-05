package com.example.kira.catalogservice.data.dto.response;

import com.example.kira.catalogservice.data.dto.response.product.ProductDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.List;

/**
 * Catalog DTO representing a product group (by category or common)
 */

@Data
@NoArgsConstructor @AllArgsConstructor
@Builder
@Schema(description = "Catalog DTO")
public class CatalogDto {
    @Schema(description = "Catalog unique ID")
    private String id;

    @Schema(description = "Catalog name")
    private String name;

    @Schema(description = "Category ID for this catalog, null if common catalog")
    private String categoryId;

    @Schema(description = "List of products in this catalog")
    private List<ProductDto> products;
}
