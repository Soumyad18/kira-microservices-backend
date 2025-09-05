package com.example.kira.catalogservice.data.dto.response.product;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Product image DTO
 */

@Data
@NoArgsConstructor @AllArgsConstructor
@Builder
@Schema(description = "Image data of product")
public class Image {
    @Schema(description = "Image byte array")
    private byte[] data;
}
