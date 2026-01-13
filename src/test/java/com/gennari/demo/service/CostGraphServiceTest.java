package com.gennari.demo.service;

import com.gennari.demo.exception.InvalidCostException;
import com.gennari.demo.exception.SalePointNotFoundException;
import com.gennari.demo.model.dto.NeighborDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CostGraphServiceTest {

    private CostGraphService costGraphService;
    private SalePointService salePointService;

    @BeforeEach
    void setUp() {
        salePointService = new SalePointService();
        salePointService.initializeCache();

        costGraphService = new CostGraphService(salePointService);
        costGraphService.initializeGraph();
    }

    @Test
    void initializeGraph_ShouldLoad14Edges() {
        // Verify by checking neighbors of known nodes
        List<NeighborDTO> neighborsOf1 = costGraphService.getNeighbors(1);
        assertEquals(3, neighborsOf1.size()); // 1 connects to 2, 3, 4

        List<NeighborDTO> neighborsOf5 = costGraphService.getNeighbors(5);
        assertEquals(4, neighborsOf5.size()); // 5 connects to 4, 2, 8, 10
    }

    @Test
    void initializeGraph_ShouldCreateSymmetricEdges() {
        List<NeighborDTO> neighborsOf1 = costGraphService.getNeighbors(1);
        List<NeighborDTO> neighborsOf2 = costGraphService.getNeighbors(2);

        // If 1 connects to 2, then 2 should connect to 1
        assertTrue(neighborsOf1.stream().anyMatch(n -> n.id() == 2));
        assertTrue(neighborsOf2.stream().anyMatch(n -> n.id() == 1));

        // Verify cost is same in both directions
        Integer cost1to2 = neighborsOf1.stream().filter(n -> n.id() == 2).findFirst().get().cost();
        Integer cost2to1 = neighborsOf2.stream().filter(n -> n.id() == 1).findFirst().get().cost();
        assertEquals(cost1to2, cost2to1);
    }

    @Test
    void addEdge_WhenNew_ShouldCreateBidirectionalConnection() {
        // Add new edge between nodes that exist
        costGraphService.addEdge(1, 5, 20);

        List<NeighborDTO> neighborsOf1 = costGraphService.getNeighbors(1);
        List<NeighborDTO> neighborsOf5 = costGraphService.getNeighbors(5);

        assertTrue(neighborsOf1.stream().anyMatch(n -> n.id() == 5 && n.cost() == 20));
        assertTrue(neighborsOf5.stream().anyMatch(n -> n.id() == 1 && n.cost() == 20));
    }

    @Test
    void addEdge_WhenExists_ShouldUpdateCost() {
        // Update existing edge 1-2 (originally cost 2)
        costGraphService.addEdge(1, 2, 10);

        List<NeighborDTO> neighborsOf1 = costGraphService.getNeighbors(1);
        Integer newCost = neighborsOf1.stream()
                .filter(n -> n.id() == 2)
                .findFirst()
                .get()
                .cost();

        assertEquals(10, newCost);
    }

    @Test
    void addEdge_WhenNegativeCost_ShouldThrowException() {
        assertThrows(InvalidCostException.class, () -> costGraphService.addEdge(1, 2, -5));
    }

    @Test
    void addEdge_WhenSalePointNotExists_ShouldThrowException() {
        assertThrows(SalePointNotFoundException.class, () -> costGraphService.addEdge(1, 999, 10));
    }

    @Test
    void removeEdge_WhenExists_ShouldRemoveBothDirections() {
        // Remove existing edge 1-2
        costGraphService.removeEdge(1, 2);

        List<NeighborDTO> neighborsOf1 = costGraphService.getNeighbors(1);
        List<NeighborDTO> neighborsOf2 = costGraphService.getNeighbors(2);

        assertFalse(neighborsOf1.stream().anyMatch(n -> n.id() == 2));
        assertFalse(neighborsOf2.stream().anyMatch(n -> n.id() == 1));
    }

    @Test
    void removeEdge_WhenNotExists_ShouldThrowException() {
        assertThrows(InvalidCostException.class, () -> costGraphService.removeEdge(1, 9));
    }

    @Test
    void getNeighbors_WhenHasConnections_ShouldReturnWithNames() {
        List<NeighborDTO> neighbors = costGraphService.getNeighbors(1);

        assertFalse(neighbors.isEmpty());
        // Verify neighbors have names
        neighbors.forEach(neighbor -> {
            assertNotNull(neighbor.name());
            assertFalse(neighbor.name().isBlank());
        });

        // Check specific neighbor (1 connects to 2 with cost 2)
        NeighborDTO neighbor2 = neighbors.stream()
                .filter(n -> n.id() == 2)
                .findFirst()
                .orElseThrow();
        assertEquals("GBA_1", neighbor2.name());
        assertEquals(2, neighbor2.cost());
    }

    @Test
    void getNeighbors_WhenIsolated_ShouldReturnEmptyList() {
        // Node 9 only connects to 8, remove that connection
        costGraphService.removeEdge(8, 9);
        List<NeighborDTO> neighbors = costGraphService.getNeighbors(9);

        assertTrue(neighbors.isEmpty());
    }

    @Test
    void getNeighbors_WhenNotExists_ShouldThrowException() {
        assertThrows(SalePointNotFoundException.class, () -> costGraphService.getNeighbors(999));
    }

    @Test
    void getNeighbors_ShouldReturnSortedById() {
        List<NeighborDTO> neighbors = costGraphService.getNeighbors(1);

        // Verify sorted (1 connects to 2, 3, 4)
        assertEquals(2, neighbors.get(0).id());
        assertEquals(3, neighbors.get(1).id());
        assertEquals(4, neighbors.get(2).id());
    }
}
