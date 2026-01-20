package com.gennari.demo.exception;

public final class DuplicateSalePointException extends DomainException {
    public DuplicateSalePointException(String message) {
        super(message);
    }
}
