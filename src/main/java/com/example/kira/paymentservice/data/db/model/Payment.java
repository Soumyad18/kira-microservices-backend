package com.example.kira.paymentservice.data.db.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

import java.time.Instant;
import java.util.Map;

@Entity
@Data
public class Payment{
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String paymentId;
    private String orderId;
    private String entity;
    private Integer amount;
    private String currency;
    private String status;
    private String method;
    private String userId;
    private String gatewayResponseId;
    private Instant createdAt;
    private Instant updatedAt;
    @Lob
    private String providerData;
    @ElementCollection
    private Map<String, String> notes;
    private String receipt;
    private String refundStatus;
    private String vpa;
    private String cardLast4;
    private String cardType;
    private String errorCode;
    private String errorDescription;
    private Boolean webhookProcessed;
}

