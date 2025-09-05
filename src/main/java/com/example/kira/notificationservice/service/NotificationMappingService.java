package com.example.kira.notificationservice.service;

import com.example.kira.notificationservice.config.NotificationMapping;
import com.example.kira.notificationservice.data.db.enums.Channel;
import com.example.kira.notificationservice.data.db.enums.EventType;
import com.example.kira.notificationservice.data.db.enums.Role;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class NotificationMappingService {
    
    private final Map<EventType, NotificationMapping> mappings;
    
    public NotificationMappingService() {
        this.mappings = initializeMappings();
    }
    
    @Cacheable(value = "eventMappings", key = "#eventType")
    public NotificationMapping getMapping(EventType eventType) {
        return mappings.get(eventType);
    }
    
    @Cacheable(value = "eventMappings", key = "'recipients_' + #eventType")
    public List<Role> getRecipients(EventType eventType) {
        NotificationMapping mapping = mappings.get(eventType);
        return mapping != null ? mapping.getRecipients() : List.of();
    }
    
    @Cacheable(value = "eventMappings", key = "'channels_' + #eventType + '_' + #role")
    public List<Channel> getChannels(EventType eventType, Role role) {
        NotificationMapping mapping = mappings.get(eventType);
        if (mapping == null) return List.of();
        
        // Handle mixed channel scenarios
        if (mapping.getRoleChannelMapping() != null) {
            return mapping.getRoleChannelMapping().getOrDefault(role, List.of());
        }
        
        return mapping.getChannels();
    }
    
    @Cacheable(value = "notificationTemplates", key = "'templates_' + #eventType + '_' + #role")
    public List<String> getTemplates(EventType eventType, Role role) {
        NotificationMapping mapping = mappings.get(eventType);
        if (mapping == null) return List.of();
        
        // Handle role-specific templates
        if (mapping.getRoleTemplateMapping() != null) {
            return mapping.getRoleTemplateMapping().getOrDefault(role, List.of());
        }
        
        return mapping.getTemplates();
    }
    
    private Map<EventType, NotificationMapping> initializeMappings() {
        Map<EventType, NotificationMapping> map = new HashMap<>();
        
        // Standard mappings
        map.put(EventType.CUSTOMER_REGISTRATION, new NotificationMapping(EventType.CUSTOMER_REGISTRATION, List.of(Role.CUSTOMER), List.of(Channel.EMAIL), List.of("WELCOME_EMAIL")));
        map.put(EventType.ORDER_CREATED, new NotificationMapping(EventType.ORDER_CREATED, List.of(Role.CUSTOMER, Role.VENDOR), List.of(Channel.EMAIL), List.of("ORDER_CREATED_EMAIL")));
        map.put(EventType.ORDER_CANCELED, new NotificationMapping(EventType.ORDER_CANCELED, List.of(Role.CUSTOMER, Role.VENDOR), List.of(Channel.EMAIL), List.of("ORDER_CANCELED_EMAIL")));
        map.put(EventType.ORDER_SHIPPED, new NotificationMapping(EventType.ORDER_SHIPPED, List.of(Role.CUSTOMER), List.of(Channel.EMAIL), List.of("ORDER_SHIPPED_EMAIL")));
        map.put(EventType.ORDER_DELIVERED, new NotificationMapping(EventType.ORDER_DELIVERED, List.of(Role.CUSTOMER, Role.VENDOR), List.of(Channel.EMAIL), List.of("ORDER_DELIVERED_EMAIL")));
        map.put(EventType.PAYMENT_SUCCEEDED, new NotificationMapping(EventType.PAYMENT_SUCCEEDED, List.of(Role.CUSTOMER, Role.VENDOR), List.of(Channel.EMAIL), List.of("PAYMENT_SUCCESS_EMAIL")));
        map.put(EventType.PRODUCT_ADDED, new NotificationMapping(EventType.PRODUCT_ADDED, List.of(Role.VENDOR, Role.ADMIN), List.of(Channel.EMAIL), List.of("PRODUCT_ADDED_EMAIL")));
        map.put(EventType.PRODUCT_REMOVED, new NotificationMapping(EventType.PRODUCT_REMOVED, List.of(Role.VENDOR, Role.ADMIN), List.of(Channel.EMAIL), List.of("PRODUCT_REMOVED_EMAIL")));
        map.put(EventType.PRODUCT_LOW_STOCK, new NotificationMapping(EventType.PRODUCT_LOW_STOCK, List.of(Role.VENDOR), List.of(Channel.EMAIL), List.of("LOW_STOCK_ALERT_EMAIL")));
        map.put(EventType.SYSTEM_ALERT, new NotificationMapping(EventType.SYSTEM_ALERT, List.of(Role.ADMIN), List.of(Channel.EMAIL, Channel.SMS), List.of("SYSTEM_ALERT_TEMPLATE")));
        
        // Mixed channel mapping for payment.failed
        Map<Role, List<Channel>> paymentFailedChannels = Map.of(
            Role.CUSTOMER, List.of(Channel.SMS),
            Role.VENDOR, List.of(Channel.EMAIL)
        );
        Map<Role, List<String>> paymentFailedTemplates = Map.of(
            Role.CUSTOMER, List.of("PAYMENT_FAILED_SMS"),
            Role.VENDOR, List.of("PAYMENT_FAILED_EMAIL")
        );
        map.put(EventType.PAYMENT_FAILED, new NotificationMapping(EventType.PAYMENT_FAILED, paymentFailedChannels, paymentFailedTemplates));
        
        return map;
    }
}