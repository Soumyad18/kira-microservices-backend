package com.example.kira.notificationservice.data.db.model;

import lombok.Data;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.UUID;

@Data
public abstract class BaseDocument {
    @Id
    private UUID id;

    @CreatedDate
    @Field("created_at")
    @Indexed
    private Instant createdAt;

    @LastModifiedDate
    @Field("updated_at")
    @Indexed
    private Instant updatedAt;

    @CreatedBy
    @Field("created_by")
    private String createdBy;
    
    @LastModifiedBy
    @Field("updated_by")
    private String updatedBy;

    public BaseDocument() {
        this.id = UUID.randomUUID();
    }
}