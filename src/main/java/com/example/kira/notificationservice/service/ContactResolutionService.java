package com.example.kira.notificationservice.service;

import com.example.kira.notificationservice.client.UserServiceClient;
import com.example.kira.notificationservice.client.VendorServiceClient;
import com.example.kira.notificationservice.data.db.enums.Channel;
import com.example.kira.notificationservice.data.db.enums.Role;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContactResolutionService {
    
    private final UserServiceClient userServiceClient;
    private final VendorServiceClient vendorServiceClient;
    private final AdminContactService adminContactService;
    
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[1-9]\\d{1,14}$");
    
    public String resolveContact(String recipientId, Role role, Channel channel) {
        try {
            return switch (role) {
                case CUSTOMER -> resolveCustomerContact(recipientId, channel);
                case VENDOR -> resolveVendorContact(recipientId, channel);
                case ADMIN -> resolveAdminContact(channel);
            };
        } catch (Exception e) {
            log.error("Failed to resolve contact for {} {} {}", recipientId, role, channel, e);
            // Fallback to recipientId
            return recipientId;
        }
    }
    
    @Cacheable(value = "userContacts", key = "#userId + '_' + #channel")
    private String resolveCustomerContact(String userId, Channel channel) {
        try {
            UserServiceClient.UserContact contact = userServiceClient.getUserContact(userId);
            String resolvedContact = channel == Channel.EMAIL ? contact.email() : contact.phone();
            
            if (isValidContact(resolvedContact, channel)) {
                return resolvedContact;
            } else {
                log.warn("Invalid contact format for user {}: {}", userId, resolvedContact);
                return getFallbackContact(userId, channel);
            }
        } catch (Exception e) {
            log.warn("Failed to resolve customer contact for {}, using fallback", userId, e);
            return getFallbackContact(userId, channel);
        }
    }
    
    @Cacheable(value = "vendorContacts", key = "#vendorId + '_' + #channel")
    private String resolveVendorContact(String vendorId, Channel channel) {
        try {
            VendorServiceClient.VendorContact contact = vendorServiceClient.getVendorContact(vendorId);
            String resolvedContact = channel == Channel.EMAIL ? contact.email() : contact.phone();
            
            if (isValidContact(resolvedContact, channel)) {
                return resolvedContact;
            } else {
                log.warn("Invalid contact format for vendor {}: {}", vendorId, resolvedContact);
                return getFallbackContact(vendorId, channel);
            }
        } catch (Exception e) {
            log.warn("Failed to resolve vendor contact for {}, using fallback", vendorId, e);
            return getFallbackContact(vendorId, channel);
        }
    }
    
    private String getFallbackContact(String recipientId, Channel channel) {
        // Enhanced fallback strategy
        if (isValidContact(recipientId, channel)) {
            return recipientId;
        }
        
        // Use admin contact as last resort
        log.warn("Using admin contact as fallback for recipient: {}, channel: {}", recipientId, channel);
        return adminContactService.getPrimaryAdminContact(channel);
    }
    
    private boolean isValidContact(String contact, Channel channel) {
        if (contact == null || contact.trim().isEmpty()) {
            return false;
        }
        
        return switch (channel) {
            case EMAIL -> EMAIL_PATTERN.matcher(contact).matches();
            case SMS -> PHONE_PATTERN.matcher(contact).matches();
        };
    }
    
    private String resolveAdminContact(Channel channel) {
        return adminContactService.getPrimaryAdminContact(channel);
    }
    
    @CacheEvict(value = "userContacts", key = "#userId + '_EMAIL'")
    public void evictUserEmailCache(String userId) {
        // Cache eviction method for user email
    }
    
    @CacheEvict(value = "userContacts", key = "#userId + '_SMS'")
    public void evictUserPhoneCache(String userId) {
        // Cache eviction method for user phone
    }
    
    @CacheEvict(value = "vendorContacts", key = "#vendorId + '_EMAIL'")
    public void evictVendorEmailCache(String vendorId) {
        // Cache eviction method for vendor email
    }
    
    @CacheEvict(value = "vendorContacts", key = "#vendorId + '_SMS'")
    public void evictVendorPhoneCache(String vendorId) {
        // Cache eviction method for vendor phone
    }
    
    @CacheEvict(value = {"userContacts", "vendorContacts"}, allEntries = true)
    public void evictAllContactsCache() {
        // Clear all contact caches
    }
}