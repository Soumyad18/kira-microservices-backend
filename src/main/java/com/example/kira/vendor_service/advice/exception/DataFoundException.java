package com.example.kira.vendor_service.advice.exception;

import org.springframework.web.bind.annotation.RestControllerAdvice;


public class DataFoundException extends RuntimeException{
    public DataFoundException(String message) {
        super(message);
    }
}
