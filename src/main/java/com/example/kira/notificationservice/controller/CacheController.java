package com.example.kira.notificationservice.controller;

import com.example.kira.notificationservice.service.CacheService;
import com.example.kira.notificationservice.service.ContactResolutionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.CacheManager;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/cache")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Cache Management", description = "Cache administration operations (Admin only)")
public class CacheController {
    
    private final CacheService cacheService;
    private final ContactResolutionService contactResolutionService;
    private final CacheManager cacheManager;
    
    @Operation(summary = "Evict Customer Cache", description = "Clear cache entries for a specific customer")
    @ApiResponse(responseCode = "200", description = "Cache evicted successfully")
    @DeleteMapping("/contacts/customer/{customerId}")
    public ResponseEntity<Void> evictCustomerCache(
        @Parameter(description = "Customer ID", required = true) @PathVariable String customerId) {
        contactResolutionService.evictCustomerEmailCache(customerId);
        contactResolutionService.evictCustomerPhoneCache(customerId);
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("/contacts/vendor/{vendorId}")
    public ResponseEntity<Void> evictVendorCache(@PathVariable String vendorId) {
        contactResolutionService.evictVendorEmailCache(vendorId);
        contactResolutionService.evictVendorPhoneCache(vendorId);
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("/contacts/all")
    public ResponseEntity<Void> evictAllContactsCache() {
        contactResolutionService.evictAllContactsCache();
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("/pattern/{pattern}")
    public ResponseEntity<Void> evictCachePattern(@PathVariable String pattern) {
        cacheService.deletePattern(pattern);
        return ResponseEntity.ok().build();
    }
    
    @Operation(summary = "Get Cache Statistics", description = "Retrieve cache usage statistics")
    @ApiResponse(responseCode = "200", description = "Cache statistics retrieved")
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getCacheStats() {
        Map<String, Object> stats = Map.of(
            "cacheNames", cacheManager.getCacheNames(),
            "customerContactsExists", Objects.requireNonNull(cacheManager.getCache("customerContacts")).getName(),
            "vendorContactsExists", Objects.requireNonNull(cacheManager.getCache("vendorContacts")).getName(),
            "eventMappingsExists", Objects.requireNonNull(cacheManager.getCache("eventMappings")).getName()
        );
        return ResponseEntity.ok(stats);
    }
    
    @PostMapping("/warmup")
    public ResponseEntity<Void> warmupCache() {
        // Could implement cache warming logic here
        return ResponseEntity.ok().build();
    }
}