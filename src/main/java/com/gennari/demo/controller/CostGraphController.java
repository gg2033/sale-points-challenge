package com.gennari.demo.controller;

import com.gennari.demo.model.dto.CostDTO;
import com.gennari.demo.model.dto.NeighborDTO;
import com.gennari.demo.model.dto.ShortestPathDTO;
import com.gennari.demo.service.CostGraphService;
import com.gennari.demo.service.DijkstraService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/costs")
@RequiredArgsConstructor
public class CostGraphController {

    private final CostGraphService costGraphService;
    private final DijkstraService dijkstraService;

    @PostMapping
    public ResponseEntity<CostDTO> addCost(@RequestBody CostDTO dto) {
        costGraphService.addEdge(dto.salePointIdA(), dto.salePointIdB(), dto.cost());
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @DeleteMapping
    public ResponseEntity<Void> removeCost(
            @RequestParam Integer salePointIdA,
            @RequestParam Integer salePointIdB) {
        costGraphService.removeEdge(salePointIdA, salePointIdB);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{salePointId}/neighbors")
    public ResponseEntity<List<NeighborDTO>> getNeighbors(@PathVariable Integer salePointId) {
        List<NeighborDTO> neighbors = costGraphService.getNeighbors(salePointId);
        return ResponseEntity.ok(neighbors);
    }

    @GetMapping("/shortest-path")
    public ResponseEntity<ShortestPathDTO> getShortestPath(
            @RequestParam Integer from,
            @RequestParam Integer to) {
        ShortestPathDTO result = dijkstraService.findShortestPath(from, to);
        return ResponseEntity.ok(result);
    }
}
