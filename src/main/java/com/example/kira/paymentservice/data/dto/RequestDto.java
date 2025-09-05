package com.example.kira.paymentservice.data.dto;


import lombok.Data;


@Data
public class RequestDto {
    private String orderId;
    private Double amount;
    private String customerId;
    private String paymentMode;
}
