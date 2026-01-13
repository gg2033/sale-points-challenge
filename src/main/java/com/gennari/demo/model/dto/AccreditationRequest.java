package com.gennari.demo.model.dto;

import java.math.BigDecimal;

public record AccreditationRequest(
        BigDecimal amount,
        Integer salePointId
) {
    public AccreditationRequest {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (salePointId == null || salePointId <= 0) {
            throw new IllegalArgumentException("Sale point ID must be positive");
        }
    }
}
