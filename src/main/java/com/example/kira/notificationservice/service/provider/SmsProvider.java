package com.example.kira.notificationservice.service.provider;

import com.example.kira.notificationservice.advice.ChannelProviderException;
import com.example.kira.notificationservice.data.db.enums.Channel;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SmsProvider implements ChannelProvider {
    
    private final ObjectMapper objectMapper;
    
    @Value("${twilio.phone-number}")
    private String fromPhoneNumber;
    
    @Override
    @CircuitBreaker(name = "sms-provider", fallbackMethod = "sendSmsFallback")
    @Retry(name = "notification")
    @TimeLimiter(name = "notification")
    public void send(String recipient, String templateId, Map<String, Object> payload) {
        try {
            String messageBody = createSmsBody(templateId, payload);
            
            Message message = Message.creator(
                new PhoneNumber(recipient),
                new PhoneNumber(fromPhoneNumber),
                messageBody
            ).create();
            
            log.info("SMS sent successfully to {} with template {}, SID: {}", recipient, templateId, message.getSid());
        } catch (Exception e) {
            log.error("Failed to send SMS to {} with template {}", recipient, templateId, e);
            throw new ChannelProviderException(Channel.SMS, recipient, "SMS sending failed: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean isHealthy() {
        try {
            // Simple health check - could ping Twilio API
            return fromPhoneNumber != null && !fromPhoneNumber.isEmpty();
        } catch (Exception e) {
            log.error("SMS provider health check failed", e);
            return false;
        }
    }
    
    private String createSmsBody(String templateId, Map<String, Object> payload) {
        try {
            // Simple SMS body - in production, use proper templating
            return String.format("Alert: %s. Details: %s", templateId, extractKeyInfo(payload));
        } catch (Exception e) {
            log.error("Failed to create SMS body", e);
            return "Notification: " + templateId;
        }
    }
    
    private String extractKeyInfo(Map<String, Object> payload) {
        // Extract key information for SMS (keep it short)
        StringBuilder info = new StringBuilder();
        if (payload.containsKey("orderId")) info.append("Order: ").append(payload.get("orderId"));
        if (payload.containsKey("amount")) info.append(" Amount: ").append(payload.get("amount"));
        if (payload.containsKey("message")) info.append(" ").append(payload.get("message"));
        return info.toString();
    }
    
    public void sendSmsFallback(String recipient, String templateId, Map<String, Object> payload, Exception ex) {
        log.error("SMS fallback triggered for recipient: {}, template: {}", recipient, templateId, ex);
        // Could implement alternative SMS provider or queue for later retry
        throw new ChannelProviderException(Channel.SMS, recipient, "SMS service unavailable, fallback triggered", ex);
    }
}