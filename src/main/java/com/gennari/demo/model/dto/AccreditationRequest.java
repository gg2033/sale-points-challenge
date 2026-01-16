package com.gennari.demo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Request payload for creating a new accreditation")
public record AccreditationRequest(
        @Schema(description = "Transaction amount", example = "1500.75", minimum = "0.01")
        BigDecimal amount,

        @Schema(description = "ID of the sale point for this accreditation", example = "1", minimum = "1")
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
