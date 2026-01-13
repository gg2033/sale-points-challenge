package com.gennari.demo.model.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccreditationResponse(
        Long id,
        BigDecimal amount,
        Integer salePointId,
        String salePointName,
        LocalDateTime receptionDate
) {}
