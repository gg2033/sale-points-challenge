package com.gennari.demo.exception;

public final class SalePointNotFoundException extends DomainException {
    public SalePointNotFoundException(String message) {
        super(message);
    }
}
