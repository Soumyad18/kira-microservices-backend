package com.example.kira.vendor_service.advice;

import com.example.kira.vendor_service.advice.exception.*;
import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


@RestControllerAdvice

public class GlobalExceptionHandler {

    // Handle DataFoundException (e.g., vendor already exists, duplicate GST)
    @ExceptionHandler(DataFoundException.class)
    public ResponseEntity<String> handleDataFoundException(DataFoundException e){
        return  new ResponseEntity<>(e.getMessage(),HttpStatus.CONFLICT);
    }

    // Handle DataNotFoundException
    @ExceptionHandler(DataNotFoundException.class)
    public ResponseEntity<String> handleDataNotFoundException(DataNotFoundException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND); // 404 Not Found
    }

    @ExceptionHandler(FeignException.Unauthorized.class)
    public ResponseEntity<String> tokenExpiredException(FeignException.Unauthorized exception){
        return new ResponseEntity<>("Invalid or expired authentication token",HttpStatus.UNAUTHORIZED);
    }
@ExceptionHandler(InValidOperationException.class)
    public ResponseEntity<String> invalidOperation(InValidOperationException exception){
        return new ResponseEntity<>(exception.getMessage(),HttpStatus.BAD_REQUEST);
    }
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<String> handleAuthenticationExcption(AuthenticationException exception){
        return new ResponseEntity<>(exception.getMessage(),HttpStatus.BAD_REQUEST);
    }
    @ExceptionHandler(ServiceUnavailableException.class)
    public ResponseEntity<String> serviceUnavailableException(ServiceUnavailableException exception){
        return new ResponseEntity<>(exception.getMessage(),HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(InvalidVendorStatusException.class)
    public ResponseEntity<String> invalidVendorStatus(InvalidVendorStatusException exception){
        return new ResponseEntity<>(exception.getMessage(),HttpStatus.BAD_REQUEST);
    }

}
