package com.gennari.demo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "Enriched accreditation response with timestamp and sale point details")
public record AccreditationResponse(
        @Schema(description = "Unique identifier of the persisted accreditation", example = "1")
        Long id,

        @Schema(description = "Transaction amount", example = "1500.75")
        BigDecimal amount,

        @Schema(description = "Sale point ID", example = "1")
        Integer salePointId,

        @Schema(description = "Sale point name enriched from cache", example = "CABA")
        String salePointName,

        @Schema(description = "Timestamp when the accreditation was received", example = "2026-01-16T10:30:00")
        LocalDateTime receptionDate
) {}
