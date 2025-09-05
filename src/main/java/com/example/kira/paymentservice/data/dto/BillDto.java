package com.example.kira.paymentservice.data.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class BillDto {

    // --- Invoice / Order Metadata ---
    private String invoiceId;          // generated in service (INV-2025-XXXX)
    private LocalDate orderDate;       // taken from payment/order service
    private String paymentId;          // if linked to payment
    private String orderId;            // optional (from order service)

    // --- Customer Info ---
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private String customerAddress;    // extra (address is usually needed for invoices)

    // --- Products ---
    private List<ProductItemDto> items;

    // --- Totals (calculated in service) ---
    private Double totalAmount;    // sum of product price * qty
    private Double gstAmount;      // total GST
    private Double grandTotal;     // total + gst
}