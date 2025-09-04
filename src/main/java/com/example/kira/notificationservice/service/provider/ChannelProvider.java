package com.example.kira.notificationservice.service.provider;

import java.util.Map;

public interface ChannelProvider {
    
    void send(String recipient, String templateId, Map<String, Object> payload);
    
    boolean isHealthy();
}