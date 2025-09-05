package com.example.kira.paymentservice.data.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ResponseDto {
    private Boolean error;
    private Object data;
    private String message;
}
