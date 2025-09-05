package com.example.kira.paymentservice.advice.exception;

// InvalidBillDataException.java

/**
 * Thrown when incoming bill/customer/product data is invalid or missing.
 * This is a programming/client error (400).
 */
public class InvalidBillDataException extends RuntimeException {
    public InvalidBillDataException(String message) { super(message); }
    public InvalidBillDataException(String message, Throwable cause) { super(message, cause); }
}
