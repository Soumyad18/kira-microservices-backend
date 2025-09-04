package com.example.kira.notificationservice.data.dto.request;

import com.example.kira.notificationservice.data.db.enums.NotificationStatus;
import com.example.kira.notificationservice.data.db.enums.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.Instant;

@Data
public class NotificationQueryRequest {
    
    @NotBlank
    private String recipientId;
    
    @NotNull
    private Role role;
    
    private NotificationStatus status;
    
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private Instant from;
    
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private Instant to;
    
    private int page = 0;
    private int size = 20;
}