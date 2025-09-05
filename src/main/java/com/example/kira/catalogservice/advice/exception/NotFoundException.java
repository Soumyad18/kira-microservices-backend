package com.example.kira.catalogservice.advice.exception;

/**
 * Custom NotFound exception.
 */

public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
