package com.gennari.demo.model.dto;

public record CostDTO(Integer salePointIdA, Integer salePointIdB, Integer cost) {
    public CostDTO {
        if (salePointIdA == null || salePointIdA <= 0) {
            throw new IllegalArgumentException("Sale point ID A must be positive");
        }
        if (salePointIdB == null || salePointIdB <= 0) {
            throw new IllegalArgumentException("Sale point ID B must be positive");
        }
        if (cost == null || cost < 0) {
            throw new IllegalArgumentException("Cost cannot be negative");
        }
        if (salePointIdA.equals(salePointIdB) && cost != 0) {
            throw new IllegalArgumentException("Self-loop cost must be 0");
        }
    }
}
