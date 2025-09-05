package com.example.kira.catalogservice.data.db.model;

import lombok.Data;
import org.springframework.data.annotation.*;

import java.time.LocalDateTime;

/**
 * Base entity for all DB entities with audit fields.
 */

@Data
public abstract class BaseEntity {
    @Id
    private String uuid;
    @CreatedDate
    private LocalDateTime createdAt;
    @LastModifiedDate
    private LocalDateTime updatedAt;
    @CreatedBy
    private String createdBy;
    @LastModifiedBy
    private String updatedBy;
}
