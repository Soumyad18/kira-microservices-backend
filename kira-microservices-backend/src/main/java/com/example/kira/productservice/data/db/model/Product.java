package com.example.kira.productservice.data.db.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "products")
public class Product {
    @Id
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
