package com.example.kira.catalogservice.advice.exception;

/**
 * Custom BadRequest exception.
 */

public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
