package com.example.kira.notificationservice.controller;

import com.example.kira.notificationservice.data.db.enums.Role;
import com.example.kira.notificationservice.data.db.model.Notification;
import com.example.kira.notificationservice.data.dto.request.NotificationQueryRequest;
import com.example.kira.notificationservice.data.dto.request.SendNotificationRequest;
import com.example.kira.notificationservice.data.dto.response.NotificationResponse;
import com.example.kira.notificationservice.service.NotificationService;
import com.example.kira.notificationservice.service.RateLimitService;
import com.example.kira.notificationservice.utility.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "Notification management operations")
public class NotificationController {
    
    private final NotificationService notificationService;
    private final JwtUtil jwtUtil;
    private final RateLimitService rateLimitService;
    
    @Operation(
        summary = "Send Direct Notification",
        description = "Send a notification directly to a specific recipient through specified channels"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Notification sent successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded")
    })
    @PostMapping("/send")
    public ResponseEntity<Void> sendNotification(
        @Parameter(description = "Notification request details", required = true)
        @Valid @RequestBody SendNotificationRequest request) {
        String recipientId = request.getRecipientId(); // Use from request since JWT is disabled
        
        // Validate required fields
        if (recipientId == null || recipientId.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        
        if (!rateLimitService.isAllowedForNotification(recipientId)) {
            return ResponseEntity.status(429).build(); // Too Many Requests
        }
        
        notificationService.sendDirectNotification(
            request.getEventType(),
            recipientId,
            request.getRole(),
            request.getChannels(),
            request.getPayload()
        );
        
        return ResponseEntity.ok().build();
    }
    
    @Operation(
        summary = "Get Notifications",
        description = "Retrieve notifications for a recipient with optional filtering by status and date range"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Notifications retrieved successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid query parameters"),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded")
    })
    @GetMapping
    public ResponseEntity<Page<NotificationResponse>> getNotifications(
        @Parameter(description = "Query parameters for filtering notifications")
        @Valid NotificationQueryRequest request) {
        String recipientId = request.getRecipientId(); // Use from request since JWT is disabled
        
        // Validate required fields
        if (recipientId == null || recipientId.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        
        if (!rateLimitService.isAllowedForApi(recipientId)) {
            return ResponseEntity.status(429).build(); // Too Many Requests
        }
        
        Role role = request.getRole();
        
        // Validate pagination parameters
        int page = Math.max(0, request.getPage());
        int size = Math.min(Math.max(1, request.getSize()), 100); // Max 100 items per page
        
        Pageable pageable = PageRequest.of(page, size);
        
        Page<Notification> notifications;
        if (request.getStatus() != null) {
            notifications = notificationService.getNotificationsByStatus(recipientId, role, request.getStatus(), pageable);
        } else if (request.getFrom() != null && request.getTo() != null) {
            notifications = notificationService.getNotificationsByDateRange(recipientId, role, request.getFrom(), request.getTo(), pageable);
        } else {
            notifications = notificationService.getNotifications(recipientId, role, pageable);
        }
        
        Page<NotificationResponse> response = notifications.map(this::toResponse);
        return ResponseEntity.ok(response);
    }
    
    @Operation(
        summary = "Get Notification by ID",
        description = "Retrieve a specific notification by its unique identifier"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Notification found"),
        @ApiResponse(responseCode = "404", description = "Notification not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<NotificationResponse> getNotification(
        @Parameter(description = "Notification unique identifier", required = true)
        @PathVariable UUID id) {
        Optional<Notification> notification = notificationService.getNotificationById(id);
        return notification.map(n -> ResponseEntity.ok(toResponse(n)))
                          .orElse(ResponseEntity.notFound().build());
    }
    
    @Operation(
        summary = "Resend Notification",
        description = "Resend a failed notification (Admin only operation)"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Notification resent successfully"),
        @ApiResponse(responseCode = "404", description = "Notification not found"),
        @ApiResponse(responseCode = "403", description = "Admin access required")
    })
    @PostMapping("/{id}/resend")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> resendNotification(
        @Parameter(description = "Notification ID to resend", required = true)
        @PathVariable UUID id) {
        notificationService.resendNotification(id);
        return ResponseEntity.ok().build();
    }
    
    private NotificationResponse toResponse(Notification notification) {
        NotificationResponse response = new NotificationResponse();
        response.setId(notification.getId());
        response.setEventType(notification.getEventType());
        response.setRecipientId(notification.getRecipientId());
        response.setResolvedRole(notification.getResolvedRole());
        response.setChannels(notification.getChannels());
        response.setPayload(notification.getPayload());
        response.setStatus(notification.getStatus());
        response.setLastError(notification.getLastError());
        response.setCreatedAt(notification.getCreatedAt());
        response.setSentAt(notification.getSentAt());
        return response;
    }
}