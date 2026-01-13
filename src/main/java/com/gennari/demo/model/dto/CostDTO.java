package com.gennari.demo.model.dto;

public record CostDTO(Integer salePointIdA, Integer salePointIdB, Integer cost) {
    // Validation is handled at service layer to allow testing invalid inputs
}
