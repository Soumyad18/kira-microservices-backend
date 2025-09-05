package com.example.kira.notificationservice.data.dto.request;

import com.example.kira.notificationservice.data.db.enums.Channel;
import com.example.kira.notificationservice.data.db.enums.Role;
import com.example.kira.notificationservice.data.dto.validation.ValidEventType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Schema(description = "Request to send a direct notification")
public class SendNotificationRequest {
    
    @Schema(description = "Type of event triggering the notification", example = "customer.registration")
    @NotBlank
    @ValidEventType
    private String eventType;
    
    @Schema(description = "Unique identifier of the notification recipient", example = "customer123")
    @NotBlank
    @jakarta.validation.constraints.Size(min = 1, max = 255)
    private String recipientId;
    
    @Schema(description = "Role of the recipient", example = "CUSTOMER")
    @NotNull
    private Role role;
    
    @Schema(description = "Channels through which to send the notification", example = "[EMAIL, SMS]")
    @NotEmpty
    private List<Channel> channels;
    
    @Schema(description = "Notification payload data", example = "{\"customerName\": \"John Doe\", \"message\": \"Welcome!\"}")
    @NotNull
    private Map<String, Object> payload;
}