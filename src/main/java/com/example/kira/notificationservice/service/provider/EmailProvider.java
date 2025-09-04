package com.example.kira.notificationservice.service.provider;

import com.example.kira.notificationservice.advice.ChannelProviderException;
import com.example.kira.notificationservice.data.db.enums.Channel;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailProvider implements ChannelProvider {
    
    private final JavaMailSender mailSender;
    private final ObjectMapper objectMapper;
    
    @Override
    @CircuitBreaker(name = "email-provider", fallbackMethod = "sendEmailFallback")
    @Retry(name = "notification")
    @TimeLimiter(name = "notification")
    public void send(String recipient, String templateId, Map<String, Object> payload) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(recipient);
            message.setSubject("Notification: " + templateId);
            message.setText(createEmailBody(templateId, payload));
            
            mailSender.send(message);
            log.info("Email sent successfully to {} with template {}", recipient, templateId);
        } catch (Exception e) {
            log.error("Failed to send email to {} with template {}", recipient, templateId, e);
            throw new ChannelProviderException(Channel.EMAIL, recipient, "Email sending failed: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean isHealthy() {
        try {
            // Simple health check - could be enhanced
            return mailSender != null;
        } catch (Exception e) {
            log.error("Email provider health check failed", e);
            return false;
        }
    }
    
    private String createEmailBody(String templateId, Map<String, Object> payload) {
        try {
            return String.format("Template: %s\nPayload: %s", templateId, objectMapper.writeValueAsString(payload));
        } catch (Exception e) {
            log.error("Failed to create email body", e);
            return "Template: " + templateId + "\nPayload: " + payload.toString();
        }
    }
    
    public void sendEmailFallback(String recipient, String templateId, Map<String, Object> payload, Exception ex) {
        log.error("Email fallback triggered for recipient: {}, template: {}", recipient, templateId, ex);
        // Could implement alternative email provider or queue for later retry
        throw new ChannelProviderException(Channel.EMAIL, recipient, "Email service unavailable, fallback triggered", ex);
    }
}