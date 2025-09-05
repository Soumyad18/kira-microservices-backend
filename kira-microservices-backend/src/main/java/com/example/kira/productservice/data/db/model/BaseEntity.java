package com.example.kira.productservice.data.db.model;


import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;

import java.util.Date;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public abstract class BaseEntity {

    private String uuid = UUID.randomUUID().toString();

    @CreatedDate
    private Date createdAt;

    @CreatedBy
    @Column(updatable = false)
    private String createdBy;

    @CreatedDate
    private Date updatedAt;

    @LastModifiedBy
    private String updatedBy;
}

