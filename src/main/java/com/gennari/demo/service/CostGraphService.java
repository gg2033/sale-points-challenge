package com.gennari.demo.service;

import com.gennari.demo.exception.InvalidCostException;
import com.gennari.demo.model.dto.NeighborDTO;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class CostGraphService {

    private final SalePointService salePointService;
    private final ConcurrentHashMap<Integer, ConcurrentHashMap<Integer, Integer>> adjacencyList = new ConcurrentHashMap<>();

    @PostConstruct
    public void initializeGraph() {
        log.info("Initializing cost graph with default edges");
        addEdge(1, 2, 2);
        addEdge(1, 3, 3);
        addEdge(2, 3, 5);
        addEdge(2, 4, 10);
        addEdge(1, 4, 11);
        addEdge(4, 5, 5);
        addEdge(2, 5, 14);
        addEdge(6, 7, 32);
        addEdge(8, 9, 11);
        addEdge(10, 7, 5);
        addEdge(3, 8, 10);
        addEdge(5, 8, 30);
        addEdge(10, 5, 5);
        addEdge(4, 6, 6);
        log.info("Cost graph initialized with 14 edges");
    }

    public void addEdge(Integer idA, Integer idB, Integer cost) {
        // Validate nodes exist
        salePointService.getSalePointById(idA);
        salePointService.getSalePointById(idB);

        // Validate cost
        if (cost < 0) {
            throw new InvalidCostException("Cost cannot be negative");
        }
        if (idA.equals(idB) && cost != 0) {
            throw new InvalidCostException("Self-loop cost must be 0");
        }

        // Add bidirectional edge (undirected graph)
        adjacencyList.computeIfAbsent(idA, k -> new ConcurrentHashMap<>()).put(idB, cost);
        adjacencyList.computeIfAbsent(idB, k -> new ConcurrentHashMap<>()).put(idA, cost);

        log.info("Added edge: {} <-> {} with cost {}", idA, idB, cost);
    }

    public void removeEdge(Integer idA, Integer idB) {
        // Validate nodes exist
        salePointService.getSalePointById(idA);
        salePointService.getSalePointById(idB);

        // Remove bidirectional edge
        boolean removedA = adjacencyList.computeIfPresent(idA, (k, neighbors) -> {
            neighbors.remove(idB);
            return neighbors.isEmpty() ? null : neighbors;
        }) != null;

        boolean removedB = adjacencyList.computeIfPresent(idB, (k, neighbors) -> {
            neighbors.remove(idA);
            return neighbors.isEmpty() ? null : neighbors;
        }) != null;

        if (!removedA && !removedB) {
            throw new InvalidCostException("No edge exists between " + idA + " and " + idB);
        }

        log.info("Removed edge: {} <-> {}", idA, idB);
    }

    public List<NeighborDTO> getNeighbors(Integer salePointId) {
        // Validate node exists
        salePointService.getSalePointById(salePointId);

        ConcurrentHashMap<Integer, Integer> neighbors = adjacencyList.get(salePointId);
        if (neighbors == null || neighbors.isEmpty()) {
            return new ArrayList<>();
        }

        return neighbors.entrySet().stream()
                .map(entry -> {
                    String name = salePointService.getSalePointById(entry.getKey()).name();
                    return new NeighborDTO(entry.getKey(), name, entry.getValue());
                })
                .sorted((a, b) -> a.id().compareTo(b.id()))
                .toList();
    }

    public ConcurrentHashMap<Integer, ConcurrentHashMap<Integer, Integer>> getAdjacencyList() {
        return adjacencyList;
    }
}
