package com.example.kira.paymentservice.advice.exception;
// InvoicePublishException.java

/**
 * Thrown when publishing the invoice event (Kafka/Rabbit) fails.
 */
public class InvoicePublishException extends RuntimeException {
    public InvoicePublishException(String message) { super(message); }
    public InvoicePublishException(String message, Throwable cause) { super(message, cause); }
}

