package com.example.kira.catalogservice.config;

import com.example.kira.catalogservice.data.db.model.BaseEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.mapping.event.AbstractMongoEventListener;
import org.springframework.data.mongodb.core.mapping.event.BeforeConvertEvent;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Audit listener for MongoDB entities.
 */

@Slf4j
@Component
public class AuditListener extends AbstractMongoEventListener<BaseEntity> {
    @Override
    public void onBeforeConvert(BeforeConvertEvent<BaseEntity> event) {
        try {
            if (event == null || event.getSource() == null) {
                log.warn("Received null event or source in AuditListener");
                return;
            }

            LocalDateTime now = LocalDateTime.now();
            BaseEntity entity = event.getSource();

            if (entity.getCreatedAt() == null) {
                entity.setCreatedAt(now);
            }
            entity.setUpdatedAt(now);
        } catch (Exception e) {
            log.error("Error in AuditListener: {}", e.getMessage(), e);
        }
    }
}
