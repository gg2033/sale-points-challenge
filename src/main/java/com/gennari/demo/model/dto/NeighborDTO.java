package com.gennari.demo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Neighbor sale point with associated travel cost")
public record NeighborDTO(
        @Schema(description = "ID of the neighboring sale point", example = "2")
        Integer id,

        @Schema(description = "Name of the neighboring sale point", example = "GBA_1")
        String name,

        @Schema(description = "Cost to reach this neighbor", example = "2")
        Integer cost
) {}
