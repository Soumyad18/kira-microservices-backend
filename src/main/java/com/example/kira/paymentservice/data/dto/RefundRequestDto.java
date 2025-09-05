package com.example.kira.paymentservice.data.dto;

import lombok.Data;

@Data
public class RefundRequestDto {
    private String paymentId;
    private String razorpayPaymentId;
    private String razorpayOrderId;
    private Integer amount;
    private String speed;
    private String orderId;
}
