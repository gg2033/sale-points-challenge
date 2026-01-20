package com.gennari.demo.exception;

public sealed class DomainException extends RuntimeException
        permits SalePointNotFoundException, DuplicateSalePointException, InvalidCostException, NoPathFoundException {
    public DomainException(String message) {
        super(message);
    }
}
