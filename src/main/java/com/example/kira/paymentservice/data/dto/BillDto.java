package com.example.kira.paymentservice.data.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class BillDto {
    private String invoiceId;
    private LocalDate orderDate;
    private String paymentId;
    private String orderId;
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private String customerAddress;
    private List<ProductItemDto> items;
    private Double totalAmount;
    private Double gstAmount;
    private Double grandTotal;
}