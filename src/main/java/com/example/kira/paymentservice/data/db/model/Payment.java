package com.example.kira.paymentservice.data.db.model;

import com.example.kira.paymentservice.data.db.enums.PaymentMethod;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;


@EqualsAndHashCode(callSuper = true)
@Entity
@Data
public class Payment extends BaseEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String paymentId;
    private String orderId;
    private String customerId;
    private Integer amount;
    private String status;
    public String invoiceId;
    private String invoicePath;
    private String razorpayPaymentId;
    private String razorpayOrderId;
    private PaymentMethod method;
    private String refundStatus;
}

