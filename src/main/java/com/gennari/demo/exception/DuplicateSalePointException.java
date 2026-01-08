package com.gennari.demo.exception;

public class DuplicateSalePointException extends RuntimeException {
    public DuplicateSalePointException(String message) {
        super(message);
    }
}
