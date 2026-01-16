package com.gennari.demo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Cost edge between two sale points in the graph")
public record CostDTO(
        @Schema(description = "ID of the first sale point", example = "1")
        Integer salePointIdA,

        @Schema(description = "ID of the second sale point", example = "2")
        Integer salePointIdB,

        @Schema(description = "Cost to travel between the sale points", example = "5", minimum = "0")
        Integer cost
) {
    // Validation is handled at service layer to allow testing invalid inputs
}
