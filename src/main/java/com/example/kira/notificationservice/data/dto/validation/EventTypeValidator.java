package com.example.kira.notificationservice.data.dto.validation;

import com.example.kira.notificationservice.data.db.enums.EventType;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class EventTypeValidator implements ConstraintValidator<ValidEventType, String> {
    
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) return false;
        
        try {
            EventType.fromValue(value);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}