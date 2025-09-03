package com.example.kira.paymentservice.data.dto;

import lombok.Data;

@Data
public class RequestDto {
    private Double amount;
    private String currency;
    private Integer customerId;
    private String receipt;
    private Object notes;
    private String paymentMode;
    private String vpa;
    private String prefillName;
    private String prefillEmail;
    private String prefillContact;
    private String description;
    private String callbackUrl;
    private Boolean partialPayment;
    private Double firstPaymentMinAmount;
}
