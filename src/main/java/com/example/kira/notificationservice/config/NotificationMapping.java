package com.example.kira.notificationservice.config;

import com.example.kira.notificationservice.data.db.enums.Channel;
import com.example.kira.notificationservice.data.db.enums.EventType;
import com.example.kira.notificationservice.data.db.enums.Role;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class NotificationMapping {
    private EventType eventType;
    private List<Role> recipients;
    private List<Channel> channels;
    private List<String> templates;
    
    // Special handling for mixed channel scenarios
    private Map<Role, List<Channel>> roleChannelMapping;
    private Map<Role, List<String>> roleTemplateMapping;
    
    public NotificationMapping(EventType eventType, List<Role> recipients, List<Channel> channels, List<String> templates) {
        this.eventType = eventType;
        this.recipients = recipients;
        this.channels = channels;
        this.templates = templates;
    }
    
    public NotificationMapping(EventType eventType, Map<Role, List<Channel>> roleChannelMapping, Map<Role, List<String>> roleTemplateMapping) {
        this.eventType = eventType;
        this.roleChannelMapping = roleChannelMapping;
        this.roleTemplateMapping = roleTemplateMapping;
    }
}