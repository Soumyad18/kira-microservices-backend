package com.example.kira.notificationservice.controller;

import com.example.kira.notificationservice.service.DlqService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/dlq")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Dead Letter Queue", description = "DLQ management operations (Admin only)")
public class DlqController {
    
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final DlqService dlqService;
    
    @Operation(summary = "Retry DLQ Message", description = "Retry processing a message from dead letter queue")
    @ApiResponse(responseCode = "200", description = "Message queued for retry")
    @PostMapping("/retry/{messageId}")
    public ResponseEntity<Void> retryDlqMessage(
        @Parameter(description = "Message ID to retry", required = true) @PathVariable String messageId, 
        @Parameter(description = "Original message content", required = true) @RequestBody Map<String, Object> originalMessage) {
        try {
            // Send to manual retry topic for reprocessing
            Map<String, Object> retryPayload = Map.of(
                "messageId", messageId,
                "originalMessage", originalMessage,
                "retryTimestamp", Instant.now(),
                "retryReason", "MANUAL_RETRY"
            );
            
            kafkaTemplate.send("notification.manual.retry", messageId, retryPayload);
            return ResponseEntity.ok().build();
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @PostMapping("/notification/{notificationId}/dlq")
    public ResponseEntity<Void> sendNotificationToDlq(@PathVariable String notificationId,
                                                     @RequestParam String reason) {
        dlqService.sendNotificationToDlq(notificationId, reason);
        return ResponseEntity.ok().build();
    }
    
    @Operation(summary = "Get DLQ Statistics", description = "Retrieve dead letter queue statistics")
    @ApiResponse(responseCode = "200", description = "DLQ statistics retrieved")
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getDlqStats() {
        // This would typically query metrics or database for DLQ statistics
        Map<String, Object> stats = Map.of(
            "dlqTopics", Map.of(
                "customer.events.DLT", "Active",
                "order.events.DLT", "Active", 
                "payment.events.DLT", "Active",
                "product.events.DLT", "Active",
                "system.events.DLT", "Active",
                "notification.failures.DLT", "Active"
            ),
            "retryTopics", Map.of(
                "notification.manual.retry", "Active"
            )
        );
        
        return ResponseEntity.ok(stats);
    }
    
    @PostMapping("/purge/{topic}")
    public ResponseEntity<Void> purgeDlqTopic(@PathVariable String topic) {
        // This would implement topic purging logic
        // Note: Kafka doesn't support direct topic purging, 
        // this would typically involve administrative operations
        return ResponseEntity.ok().build();
    }
}