package com.example.kira.vendor_service.data.db.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;



@MappedSuperclass

public  class BaseEntity {

   @GeneratedValue(strategy = GenerationType.UUID)
   @GenericGenerator(
           name = "UUID",
           strategy = "org.hibernate.id.UUIDGenerator"
   )
   private String uuid;

   @Column(name = "created_at", updatable = false)
   private LocalDateTime createdAt;

   @Column(name = "updated_at")
   private LocalDateTime updatedAt;

   @Column(name = "created_by")
   private String createdBy;

   @Column(name = "updatedBy")
   private String updatedBy;

}