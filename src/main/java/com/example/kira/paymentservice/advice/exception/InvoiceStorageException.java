package com.example.kira.paymentservice.advice.exception;
// InvoiceStorageException.java
/**
 * Thrown when storing the generated PDF to disk (or object store) fails.
 * Could be transient (permission, disk full) — a retry might succeed.
 */
public class InvoiceStorageException extends RuntimeException {
    public InvoiceStorageException(String message) { super(message); }
    public InvoiceStorageException(String message, Throwable cause) { super(message, cause); }
}

