package com.example.kira.paymentservice.data.db.model;

import com.example.kira.paymentservice.data.db.enums.PaymentMethod;
import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Map;

@Entity
@Data
public class Payment{
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String paymentId;
    private String orderId;
    private Integer amount;
    private String status;
    private String razorpayPaymentId;
    private String razorpayOrderId;
    private PaymentMethod method;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String refundStatus;
}

