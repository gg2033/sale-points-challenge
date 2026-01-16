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

/**
 * Service managing the in-memory cost graph cache for sale point connections.
 *
 * <h2>Graph Model</h2>
 * <p>The cost graph is an undirected weighted graph represented using an adjacency list.
 * Each edge connects two sale points with an associated travel cost.</p>
 *
 * <h2>Data Structure</h2>
 * <p>Uses nested {@link ConcurrentHashMap} for thread-safe operations:</p>
 * <pre>{@code
 * ConcurrentHashMap<Integer, ConcurrentHashMap<Integer, Integer>> adjacencyList
 * // adjacencyList.get(nodeA).get(nodeB) = cost from A to B
 * }</pre>
 *
 * <h2>Graph Properties</h2>
 * <ul>
 *   <li><b>Undirected</b>: All edges are bidirectional (A-B = B-A)</li>
 *   <li><b>Weighted</b>: Each edge has a non-negative integer cost</li>
 *   <li><b>Sparse</b>: Not all nodes are connected</li>
 *   <li><b>Simple</b>: No parallel edges between same pair of nodes</li>
 * </ul>
 *
 * <h2>Thread Safety</h2>
 * <p>All operations are thread-safe using {@link ConcurrentHashMap}'s atomic operations
 * like {@code computeIfAbsent} and direct put/remove operations.</p>
 *
 * @author Gustavo Gennari
 * @version 1.0
 * @see DijkstraService
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CostGraphService {

    private final SalePointService salePointService;

    /** Thread-safe adjacency list: nodeA -> (nodeB -> cost). */
    private final ConcurrentHashMap<Integer, ConcurrentHashMap<Integer, Integer>> adjacencyList = new ConcurrentHashMap<>();

    /**
     * Initializes the graph with predefined edges.
     *
     * <p>Called automatically by Spring via {@link PostConstruct} after
     * dependency injection is complete. Loads 14 default edges representing
     * the initial network topology.</p>
     *
     * <h3>Initial Edges</h3>
     * <table border="1">
     *   <tr><th>From</th><th>To</th><th>Cost</th></tr>
     *   <tr><td>1 (CABA)</td><td>2 (GBA_1)</td><td>2</td></tr>
     *   <tr><td>1 (CABA)</td><td>3 (GBA_2)</td><td>3</td></tr>
     *   <tr><td>2 (GBA_1)</td><td>3 (GBA_2)</td><td>5</td></tr>
     *   <tr><td>2 (GBA_1)</td><td>4 (Santa Fe)</td><td>10</td></tr>
     *   <tr><td>...</td><td>...</td><td>...</td></tr>
     * </table>
     */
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

    /**
     * Clears and reinitializes the graph to default state.
     *
     * <p>Useful for testing scenarios where a fresh graph state is needed.</p>
     */
    public void resetGraph() {
        log.info("Resetting cost graph");
        adjacencyList.clear();
        initializeGraph();
    }

    /**
     * Adds a bidirectional cost edge between two sale points.
     *
     * <p>Since the graph is undirected, this operation adds two entries:
     * one from A to B and one from B to A, both with the same cost.</p>
     *
     * <h3>Validation Rules</h3>
     * <ul>
     *   <li>Both sale points must exist in the cache</li>
     *   <li>Cost must be non-negative (&gt;= 0)</li>
     *   <li>Self-loops (A to A) must have cost = 0</li>
     * </ul>
     *
     * @param idA  first sale point ID
     * @param idB  second sale point ID
     * @param cost the travel cost (must be &gt;= 0)
     * @throws com.gennari.demo.exception.SalePointNotFoundException if either sale point does not exist
     * @throws InvalidCostException                                  if cost is negative or self-loop with cost != 0
     */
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

    /**
     * Removes the bidirectional edge between two sale points.
     *
     * <p>Removes both directions of the edge. If a node has no remaining
     * neighbors after removal, its entry is also removed from the adjacency list.</p>
     *
     * @param idA first sale point ID
     * @param idB second sale point ID
     * @throws com.gennari.demo.exception.SalePointNotFoundException if either sale point does not exist
     * @throws InvalidCostException                                  if no edge exists between the points
     */
    public void removeEdge(Integer idA, Integer idB) {
        // Validate nodes exist
        salePointService.getSalePointById(idA);
        salePointService.getSalePointById(idB);

        // Check if edge exists before attempting removal
        ConcurrentHashMap<Integer, Integer> neighborsA = adjacencyList.get(idA);
        boolean edgeExists = neighborsA != null && neighborsA.containsKey(idB);

        if (!edgeExists) {
            throw new InvalidCostException("No edge exists between " + idA + " and " + idB);
        }

        // Remove bidirectional edge
        neighborsA.remove(idB);
        if (neighborsA.isEmpty()) {
            adjacencyList.remove(idA);
        }

        ConcurrentHashMap<Integer, Integer> neighborsB = adjacencyList.get(idB);
        if (neighborsB != null) {
            neighborsB.remove(idA);
            if (neighborsB.isEmpty()) {
                adjacencyList.remove(idB);
            }
        }

        log.info("Removed edge: {} <-> {}", idA, idB);
    }

    /**
     * Retrieves all directly connected neighbors of a sale point.
     *
     * @param salePointId the sale point to query
     * @return list of {@link NeighborDTO} sorted by neighbor ID ascending,
     *         empty list if no neighbors
     * @throws com.gennari.demo.exception.SalePointNotFoundException if the sale point does not exist
     */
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

    /**
     * Returns the internal adjacency list for direct access.
     *
     * <p>Used by {@link DijkstraService} for efficient traversal during
     * shortest path computation.</p>
     *
     * @return the adjacency list map
     */
    public ConcurrentHashMap<Integer, ConcurrentHashMap<Integer, Integer>> getAdjacencyList() {
        return adjacencyList;
    }
}
