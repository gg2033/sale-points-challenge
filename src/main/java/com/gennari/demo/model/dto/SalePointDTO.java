package com.gennari.demo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Sale point data transfer object representing a point of sale location")
public record SalePointDTO(
        @Schema(description = "Unique identifier for the sale point", example = "1", minimum = "1")
        Integer id,

        @Schema(description = "Name of the sale point location", example = "CABA", minLength = 1)
        String name
) {
    public SalePointDTO {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID must be positive");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank");
        }
    }
}
