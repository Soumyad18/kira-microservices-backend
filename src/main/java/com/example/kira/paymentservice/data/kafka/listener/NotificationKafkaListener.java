package com.example.kira.paymentservice.data.kafka.listener;

import com.example.kira.paymentservice.data.dto.SendNotificationRequest;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Base64;

@Component
public class NotificationKafkaListener {

    @KafkaListener(topics = "invoice-topic", groupId = "notification-service")
    public void consumeInvoice(SendNotificationRequest request) {
        System.out.println("Received invoice notification for " + request.getRecipientId());

        // Decode the PDF
        byte[] pdfBytes = Base64.getDecoder().decode(request.getAttachment());

        System.out.println("Invoice ready to send via email: " + request.getFileName());
    }
}
