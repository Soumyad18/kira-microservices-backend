package com.example.kira.notificationservice.service;

import com.example.kira.notificationservice.data.db.enums.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class AdminContactService {
    
    @Value("${admin.contacts.email:admin@company.com,support@company.com}")
    private List<String> adminEmails;
    
    @Value("${admin.contacts.phone:+1234567890}")
    private List<String> adminPhones;
    
    @Value("${admin.contacts.primary.email:admin@company.com}")
    private String primaryAdminEmail;
    
    @Value("${admin.contacts.primary.phone:+1234567890}")
    private String primaryAdminPhone;
    
    public String getPrimaryAdminContact(Channel channel) {
        return channel == Channel.EMAIL ? primaryAdminEmail : primaryAdminPhone;
    }
    
    public List<String> getAllAdminContacts(Channel channel) {
        return channel == Channel.EMAIL ? adminEmails : adminPhones;
    }
    
    public Map<String, String> getAllAdminContacts() {
        return Map.of(
            "email", primaryAdminEmail,
            "phone", primaryAdminPhone
        );
    }
}