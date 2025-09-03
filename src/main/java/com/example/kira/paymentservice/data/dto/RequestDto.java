package com.example.kira.paymentservice.data.dto;

import jakarta.persistence.ElementCollection;
import lombok.Data;

import java.util.Map;

@Data
public class RequestDto {
    private String paymentId;
    private Double amount;
    private String currency;
    private Integer customerId;
    private String orderId;
    @ElementCollection
    private Map<String, String> notes;
    private String paymentMode;
}
