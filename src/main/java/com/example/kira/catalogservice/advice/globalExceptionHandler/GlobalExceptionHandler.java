package com.example.kira.catalogservice.advice.globalExceptionHandler;

import com.example.kira.catalogservice.advice.exception.BadRequestException;
import com.example.kira.catalogservice.advice.exception.NotFoundException;
import com.example.kira.catalogservice.data.dto.response.ApiError;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * Global exception handler for catalog service.
 */

@Slf4j
@RestControllerAdvice(basePackages = "com.example.kira.catalogservice.controller")
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiError> handleNotFoundException(NotFoundException e) {
        log.warn("NotFoundException: {}", e.getMessage());
        return new ResponseEntity<>(new ApiError(
                404,
                "CAT_ERR_404",
                "Not Found",
                e.getMessage()),
                HttpStatus.NOT_FOUND
        );
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiError> handleBadRequestException(BadRequestException e) {
        log.warn("BadRequestException: {}", e.getMessage());
        return new ResponseEntity<>(new ApiError(
                400,
                "CAT_ERR_400",
                "Bad Request",
                e.getMessage()),
                HttpStatus.BAD_REQUEST
        );
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public ResponseEntity<ApiError> handleValidationErrors(Exception e) {
        Map<String, String> errors;
        if (e instanceof MethodArgumentNotValidException manve) {
            errors = manve.getBindingResult()
                    .getFieldErrors()
                    .stream()
                    .collect(Collectors.toMap(FieldError::getField, FieldError::getDefaultMessage));
        } else {
            errors = ((BindException) e).getBindingResult()
                    .getFieldErrors()
                    .stream()
                    .collect(Collectors.toMap(FieldError::getField, FieldError::getDefaultMessage));
        }
        log.warn("Validation errors: {}", errors);
        return new ResponseEntity<>(new ApiError(
                422,
                "CAT_ERR_422",
                "Validation Failed",
                errors),
                HttpStatus.UNPROCESSABLE_ENTITY
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneralException(Exception e) {
        log.error("Unhandled error: ", e);
        return new ResponseEntity<>(new ApiError(
                500,
                "CAT_ERR_500",
                "Internal Server Error",
                "Unexpected error occurred"),
                HttpStatus.INTERNAL_SERVER_ERROR
        );
    }
}
