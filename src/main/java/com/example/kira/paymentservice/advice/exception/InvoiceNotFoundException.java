package com.example.kira.paymentservice.advice.exception;
// InvoiceNotFoundException.java
/**
 * Thrown when a requested invoice file is absent.
 * Controller maps to HTTP 404.
 */
public class InvoiceNotFoundException extends RuntimeException {
    public InvoiceNotFoundException(String message) { super(message); }
}

