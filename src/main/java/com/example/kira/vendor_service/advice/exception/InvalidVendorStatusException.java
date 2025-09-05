package com.example.kira.vendor_service.advice.exception;

public class InvalidVendorStatusException extends RuntimeException {
    public InvalidVendorStatusException(String message) {
        super(message);
    }
}
