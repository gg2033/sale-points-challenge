package com.gennari.demo.controller;

import com.gennari.demo.model.dto.SalePointDTO;
import com.gennari.demo.service.SalePointService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sale-points")
@RequiredArgsConstructor
@Tag(name = "Sale Points", description = "CRUD operations for sale point locations cached in-memory")
public class SalePointController {

    private final SalePointService salePointService;

    @Operation(
            summary = "Get all sale points",
            description = "Retrieves all sale points from the in-memory cache, sorted by ID ascending"
    )
    @ApiResponse(responseCode = "200", description = "Successfully retrieved all sale points")
    @GetMapping
    public ResponseEntity<List<SalePointDTO>> getAllSalePoints() {
        List<SalePointDTO> salePoints = salePointService.getAllSalePoints();
        return ResponseEntity.ok(salePoints);
    }

    @Operation(
            summary = "Get sale point by ID",
            description = "Retrieves a specific sale point by its unique identifier"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sale point found"),
            @ApiResponse(responseCode = "404", description = "Sale point not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<SalePointDTO> getSalePointById(
            @Parameter(description = "Sale point ID", example = "1")
            @PathVariable Integer id) {
        SalePointDTO salePoint = salePointService.getSalePointById(id);
        return ResponseEntity.ok(salePoint);
    }

    @Operation(
            summary = "Create new sale point",
            description = "Creates a new sale point in the in-memory cache"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Sale point created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "409", description = "Sale point with given ID already exists")
    })
    @PostMapping
    public ResponseEntity<SalePointDTO> createSalePoint(@RequestBody SalePointDTO dto) {
        SalePointDTO created = salePointService.createSalePoint(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(
            summary = "Update sale point",
            description = "Updates the name of an existing sale point"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sale point updated successfully"),
            @ApiResponse(responseCode = "404", description = "Sale point not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<SalePointDTO> updateSalePoint(
            @Parameter(description = "Sale point ID", example = "1")
            @PathVariable Integer id,
            @RequestBody SalePointDTO dto) {
        SalePointDTO updated = salePointService.updateSalePoint(id, dto.name());
        return ResponseEntity.ok(updated);
    }

    @Operation(
            summary = "Delete sale point",
            description = "Removes a sale point from the in-memory cache"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Sale point deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Sale point not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSalePoint(
            @Parameter(description = "Sale point ID", example = "1")
            @PathVariable Integer id) {
        salePointService.deleteSalePoint(id);
        return ResponseEntity.noContent().build();
    }
}
