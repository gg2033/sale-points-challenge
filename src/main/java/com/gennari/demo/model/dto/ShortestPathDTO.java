package com.gennari.demo.model.dto;

import java.util.List;

public record ShortestPathDTO(
    List<Integer> path,
    List<String> pathNames,
    Integer totalCost
) {}
