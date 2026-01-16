package com.gennari.demo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Result of shortest path calculation using Dijkstra's algorithm")
public record ShortestPathDTO(
        @Schema(description = "List of sale point IDs in the path", example = "[1, 2, 4, 5]")
        List<Integer> path,

        @Schema(description = "List of sale point names in the path", example = "[\"CABA\", \"GBA_1\", \"Santa Fe\", \"Cordoba\"]")
        List<String> pathNames,

        @Schema(description = "Total cost of the path", example = "17")
        Integer totalCost
) {}
