package com.gennari.demo.controller;

import com.gennari.demo.model.dto.AccreditationRequest;
import com.gennari.demo.model.dto.AccreditationResponse;
import com.gennari.demo.service.AccreditationService;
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
@RequestMapping("/api/accreditations")
@RequiredArgsConstructor
@Tag(name = "Accreditations", description = "Create and query accreditation transactions persisted to PostgreSQL")
public class AccreditationController {

    private final AccreditationService accreditationService;

    @Operation(
            summary = "Create accreditation",
            description = "Creates a new accreditation by enriching the request with reception timestamp and sale point name, then persisting to PostgreSQL"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Accreditation created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input (negative amount or invalid sale point ID)"),
            @ApiResponse(responseCode = "404", description = "Sale point not found in cache")
    })
    @PostMapping
    public ResponseEntity<AccreditationResponse> createAccreditation(@RequestBody AccreditationRequest request) {
        AccreditationResponse response = accreditationService.createAccreditation(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
            summary = "Get all accreditations",
            description = "Retrieves all accreditations from the database, ordered by reception date descending"
    )
    @ApiResponse(responseCode = "200", description = "Accreditations retrieved successfully")
    @GetMapping
    public ResponseEntity<List<AccreditationResponse>> getAllAccreditations() {
        List<AccreditationResponse> accreditations = accreditationService.getAllAccreditations();
        return ResponseEntity.ok(accreditations);
    }

    @Operation(
            summary = "Get accreditations by sale point",
            description = "Retrieves all accreditations for a specific sale point, ordered by reception date descending"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Accreditations retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Sale point not found")
    })
    @GetMapping("/{salePointId}")
    public ResponseEntity<List<AccreditationResponse>> getAccreditationsBySalePoint(
            @Parameter(description = "Sale point ID", example = "1")
            @PathVariable Integer salePointId) {
        List<AccreditationResponse> accreditations = accreditationService.getAccreditationsBySalePoint(salePointId);
        return ResponseEntity.ok(accreditations);
    }
}
