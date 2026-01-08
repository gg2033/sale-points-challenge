package com.gennari.demo.model.dto;

public record SalePointDTO(Integer id, String name) {
    public SalePointDTO {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID must be positive");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank");
        }
    }
}
