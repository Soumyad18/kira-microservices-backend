package com.example.kira.notificationservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/demo")
@Tag(name = "Git Demo", description = "Dummy API for Git flow demonstration")
public class GitDemoController {

    @Operation(summary = "Get demo message", description = "Returns a simple demo message")
    @GetMapping("/hello")
    public ResponseEntity<Map<String, Object>> hello() {
        log.info("Git demo endpoint called");
        return ResponseEntity.ok(Map.of(
            "message", "Hello from Git Demo API!",
            "timestamp", LocalDateTime.now(),
            "status", "success"
        ));
    }

    @Operation(summary = "Echo message", description = "Echoes back the provided message")
    @PostMapping("/echo")
    public ResponseEntity<Map<String, String>> echo(@RequestBody Map<String, String> request) {
        String message = request.getOrDefault("message", "No message provided");
        log.info("Echo request: {}", message);
        return ResponseEntity.ok(Map.of(
            "original", message,
            "echo", message.toUpperCase()
        ));
    }

    @Operation(summary = "Get status", description = "Returns API status")
    @GetMapping("/status")
    public ResponseEntity<Map<String, String>> status() {
        return ResponseEntity.ok(Map.of(
            "service", "Kira Notification Service",
            "demo", "Git Flow Demo",
            "version", "1.0.0"
        ));
    }
}
