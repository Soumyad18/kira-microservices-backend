package com.example.kira.paymentservice.data.dto;

import lombok.Data;

@Data
public class ProductItemDto {
    private String productId;
    private String name;
    private Integer quantity;
    private Double price;
    private final Double gst = 18.00;   // GST % (default constant)

    public Double getLineTotal() {
        // base = price * quantity
        Double base = price * quantity;

        // gstValue = base * (gst / 100)
        Double gstValue = base * (gst / 100);

        // total = base + gstValue
        return base + gstValue;
    }
}