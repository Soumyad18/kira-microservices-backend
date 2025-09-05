package com.example.kira.paymentservice.data.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDto {
    private String customerName;
    private String customerEmail;
    private String customerPhone;
}
