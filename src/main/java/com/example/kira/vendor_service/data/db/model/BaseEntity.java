package com.example.kira.vendor_service.data.db.model;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class) // Add this for Spring Data auditing
public abstract class BaseEntity {

   @Column(name = "uuid", updatable = false, nullable = false, unique = true)
   private String uuid;

   @CreatedDate // Use Spring Data annotation instead of manual handling
   @Column(name = "created_at", updatable = false)
   private LocalDateTime createdAt;

   @LastModifiedDate // Use Spring Data annotation instead of manual handling
   @Column(name = "updated_at")
   private LocalDateTime updatedAt;

   @Column(name = "created_by")
   private String createdBy;

   @Column(name = "updated_by")
   private String updatedBy;

   // SINGLE @PrePersist method that combines all logic
   @PrePersist
   protected void onPrePersist() {
      // Generate UUID if not set
      if (uuid == null) {
         uuid = UUID.randomUUID().toString();
      }

      // Set created timestamp if not set
      if (createdAt == null) {
         createdAt = LocalDateTime.now();
      }

      // You can set default createdBy if needed
      if (createdBy == null) {
         createdBy = "system"; // or get from security context
      }
   }

   @PreUpdate
   protected void onPreUpdate() {
      updatedAt = LocalDateTime.now();

      // You can set updatedBy if needed
      if (updatedBy == null) {
         updatedBy = "system"; // or get from security context
      }
   }
}