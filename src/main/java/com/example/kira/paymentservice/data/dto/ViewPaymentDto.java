package com.example.kira.paymentservice.data.dto;

import com.example.kira.paymentservice.data.db.enums.PaymentMethod;
import lombok.Data;


import java.time.LocalDateTime;

@Data
public class ViewPaymentDto {
    private String paymentId;
    private String orderId;
    private Integer amount;
    private String status;
    private String razorpayPaymentId;
    private String razorpayOrderId;
    private PaymentMethod method;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String refundStatus;
}
