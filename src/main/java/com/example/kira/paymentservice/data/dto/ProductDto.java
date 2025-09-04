package com.example.kira.paymentservice.data.dto;

import lombok.Data;

@Data
public class ProductDto {
    private String productId;
    private String name;
    private Integer quantity;
    private Double price;
    private final Double gst = 18.00;
}
