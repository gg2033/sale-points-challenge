package com.gennari.demo.controller;

import com.gennari.demo.model.dto.CostDTO;
import com.gennari.demo.model.dto.NeighborDTO;
import com.gennari.demo.model.dto.ShortestPathDTO;
import com.gennari.demo.service.CostGraphService;
import com.gennari.demo.service.DijkstraService;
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
@RequestMapping("/api/costs")
@RequiredArgsConstructor
@Tag(name = "Cost Graph", description = "Manage costs between sale points and calculate shortest paths using Dijkstra's algorithm")
public class CostGraphController {

    private final CostGraphService costGraphService;
    private final DijkstraService dijkstraService;

    @Operation(
            summary = "Add cost edge",
            description = "Creates a bidirectional cost edge between two sale points. The edge is symmetric (A->B cost = B->A cost)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Cost edge created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid cost (negative value or invalid self-loop)"),
            @ApiResponse(responseCode = "404", description = "One or both sale points not found")
    })
    @PostMapping
    public ResponseEntity<CostDTO> addCost(@RequestBody CostDTO dto) {
        costGraphService.addEdge(dto.salePointIdA(), dto.salePointIdB(), dto.cost());
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @Operation(
            summary = "Remove cost edge",
            description = "Removes the bidirectional cost edge between two sale points"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Cost edge removed successfully"),
            @ApiResponse(responseCode = "400", description = "Edge does not exist"),
            @ApiResponse(responseCode = "404", description = "One or both sale points not found")
    })
    @DeleteMapping
    public ResponseEntity<Void> removeCost(
            @Parameter(description = "First sale point ID", example = "1")
            @RequestParam Integer salePointIdA,
            @Parameter(description = "Second sale point ID", example = "2")
            @RequestParam Integer salePointIdB) {
        costGraphService.removeEdge(salePointIdA, salePointIdB);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Get neighbors",
            description = "Retrieves all sale points directly connected to the specified sale point with their associated costs"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Neighbors retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Sale point not found")
    })
    @GetMapping("/{salePointId}/neighbors")
    public ResponseEntity<List<NeighborDTO>> getNeighbors(
            @Parameter(description = "Sale point ID", example = "1")
            @PathVariable Integer salePointId) {
        List<NeighborDTO> neighbors = costGraphService.getNeighbors(salePointId);
        return ResponseEntity.ok(neighbors);
    }

    @Operation(
            summary = "Find shortest path",
            description = "Calculates the minimum cost path between two sale points using Dijkstra's algorithm"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Shortest path found"),
            @ApiResponse(responseCode = "404", description = "One or both sale points not found"),
            @ApiResponse(responseCode = "422", description = "No path exists between the specified sale points")
    })
    @GetMapping("/shortest-path")
    public ResponseEntity<ShortestPathDTO> getShortestPath(
            @Parameter(description = "Source sale point ID", example = "1")
            @RequestParam Integer from,
            @Parameter(description = "Destination sale point ID", example = "5")
            @RequestParam Integer to) {
        ShortestPathDTO result = dijkstraService.findShortestPath(from, to);
        return ResponseEntity.ok(result);
    }
}
