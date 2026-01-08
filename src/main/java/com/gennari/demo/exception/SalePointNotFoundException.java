package com.gennari.demo.exception;

public class SalePointNotFoundException extends RuntimeException {
    public SalePointNotFoundException(String message) {
        super(message);
    }
}
