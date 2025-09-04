package com.example.kira.productservice.data.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {
    private String productId;
    private String vendorId;
    private String name;
    private String description;
    private BigDecimal price;
    private int stock;
    private String image;
    private String categoryId;
    private Map<String, String> attributes;
}
