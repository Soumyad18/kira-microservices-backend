package com.example.kira.paymentservice.data.dto;

import com.example.kira.paymentservice.data.db.enums.PaymentMethod;
import jakarta.persistence.ElementCollection;
import lombok.Data;

import java.time.Instant;
import java.util.Map;

@Data
public class ViewPaymentDto {
    private String paymentId;
    private String orderId;
    private Integer amount;
    private String status;
    private String razorpayPaymentId;
    private PaymentMethod method;
    private Instant createdAt;
    private Instant updatedAt;
    @ElementCollection
    private Map<String, String> notes;
    private String receipt;
    private String refundId;
    private String refundStatus;
}
