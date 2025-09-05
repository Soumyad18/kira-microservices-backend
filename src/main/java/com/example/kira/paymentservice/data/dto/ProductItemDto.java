package com.example.kira.paymentservice.data.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductItemDto {
    private String productId;
    private String productName;
    private Integer quantity;
    private Double unitPrice;
    private final Double gst = 18.00;

    // derived field for Jasper (subtotal per item with GST)
    public Double getTotalPrice() {
        if (quantity == null || unitPrice == null) return 0.0;
        double base = quantity * unitPrice;
        double gstAmount = base * (gst / 100);
        return base + gstAmount;
    }
}
