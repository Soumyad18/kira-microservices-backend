package com.example.kira.paymentservice.data.dto;


import lombok.Data;


@Data
public class RequestDto {
    private String paymentId;
    private String orderId;
    private Double amount;
    private Integer customerId;
    private String paymentMode;
}
