package com.example.kira.paymentservice.advice.exception;

// InvoiceGenerationException.java

/**
 * Thrown when JasperReports fails to compile/fill the report, or some other non-I/O generation error.
 * Treated as a 500 internal error.
 */
public class InvoiceGenerationException extends RuntimeException {
    public InvoiceGenerationException(String message) { super(message); }
    public InvoiceGenerationException(String message, Throwable cause) { super(message, cause); }
}
