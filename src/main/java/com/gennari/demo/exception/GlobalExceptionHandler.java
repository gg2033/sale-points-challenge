package com.gennari.demo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<Map<String, Object>> handleDomainExceptions(DomainException ex) {
        if (ex instanceof SalePointNotFoundException spnfe) {
            return buildErrorResponse(HttpStatus.NOT_FOUND, spnfe.getMessage());
        }
        if (ex instanceof DuplicateSalePointException dpe) {
            return buildErrorResponse(HttpStatus.CONFLICT, dpe.getMessage());
        }
        if (ex instanceof InvalidCostException ice) {
            return buildErrorResponse(HttpStatus.BAD_REQUEST, ice.getMessage());
        }
        if (ex instanceof NoPathFoundException npfe) {
            return buildErrorResponse(HttpStatus.UNPROCESSABLE_ENTITY, npfe.getMessage());
        }
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(IllegalArgumentException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    private ResponseEntity<Map<String, Object>> buildErrorResponse(HttpStatus status, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        return new ResponseEntity<>(body, status);
    }
}
