package com.example.kira.paymentservice.kafka.proxy;

import com.example.kira.paymentservice.data.dto.SendNotificationRequest;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.core.io.FileSystemResource;

import java.io.File;
import java.io.IOException;
import java.util.Base64;
import java.util.concurrent.CompletableFuture;

@Service
public class NotificationKafkaClient {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String invoiceTopic;

    public NotificationKafkaClient(KafkaTemplate<String, Object> kafkaTemplate,
                                   @Value("${kafka.topic.invoice}") String invoiceTopic) {
        this.kafkaTemplate = kafkaTemplate;
        this.invoiceTopic = invoiceTopic;
    }

    /**
     * Send invoice notification (PDF as Base64 encoded string) to Kafka
     */
    public void sendNotification(FileSystemResource invoiceFile, String recipientId) {
        try {
            File file = invoiceFile.getFile();
            byte[] pdfBytes = FileUtils.readFileToByteArray(file);
            String base64Pdf = Base64.getEncoder().encodeToString(pdfBytes);

            SendNotificationRequest request = new SendNotificationRequest();
            request.setEventType("INVOICE_GENERATED");
            request.setRecipientId(recipientId);
            request.setRole("Customer");
            request.setAttachment(base64Pdf); // PDF encoded as base64
            request.setFileName(file.getName());

            CompletableFuture<SendResult<String, Object>> future =
                    kafkaTemplate.send(invoiceTopic, request);

            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    System.out.println("Sent invoice to Kafka: " + file.getName() +
                            " | offset=" + result.getRecordMetadata().offset());
                } else {
                    System.err.println("Failed to send invoice: " + ex.getMessage());
                }
            });
        } catch (IOException e) {
            throw new RuntimeException("Error reading invoice PDF", e);
        }
    }
}
