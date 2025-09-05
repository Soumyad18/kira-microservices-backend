package com.example.kira.paymentservice.data.dto;

import lombok.Data;

@Data
public class SendNotificationRequest {

    private String eventType;
    private String recipientId;
    private String role;
    private String attachment; // Base64-encoded PDF
    private String fileName;
}
