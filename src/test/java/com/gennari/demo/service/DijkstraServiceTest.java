package com.gennari.demo.service;

import com.gennari.demo.exception.NoPathFoundException;
import com.gennari.demo.exception.SalePointNotFoundException;
import com.gennari.demo.model.dto.ShortestPathDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DijkstraServiceTest {

    private DijkstraService dijkstraService;
    private CostGraphService costGraphService;
    private SalePointService salePointService;

    @BeforeEach
    void setUp() {
        salePointService = new SalePointService();
        salePointService.initializeCache();

        costGraphService = new CostGraphService(salePointService);
        costGraphService.initializeGraph();

        dijkstraService = new DijkstraService(costGraphService, salePointService);
    }

    @Test
    void findShortestPath_DirectConnection_ShouldReturnDirectPath() {
        // 1 -> 2 direct connection with cost 2
        ShortestPathDTO result = dijkstraService.findShortestPath(1, 2);

        assertEquals(2, result.path().size());
        assertEquals(1, result.path().get(0));
        assertEquals(2, result.path().get(1));
        assertEquals(2, result.totalCost());
        assertEquals("CABA", result.pathNames().get(0));
        assertEquals("GBA_1", result.pathNames().get(1));
    }

    @Test
    void findShortestPath_MultipleHops_ShouldReturnOptimalPath() {
        // 1 -> 5: Multiple optimal paths with cost 16
        // Option 1: 1->4->5 (11+5=16)
        // Option 2: 1->2->5 (2+14=16)
        ShortestPathDTO result = dijkstraService.findShortestPath(1, 5);

        // Verify path starts at 1 and ends at 5
        assertEquals(1, result.path().get(0));
        assertEquals(5, result.path().get(result.path().size() - 1));
        // Verify optimal cost
        assertEquals(16, result.totalCost());
        // Verify path names match path IDs
        assertEquals(result.path().size(), result.pathNames().size());
    }

    @Test
    void findShortestPath_SameNode_ShouldReturnSingleNode() {
        ShortestPathDTO result = dijkstraService.findShortestPath(1, 1);

        assertEquals(1, result.path().size());
        assertEquals(1, result.path().get(0));
        assertEquals(0, result.totalCost());
        assertEquals("CABA", result.pathNames().get(0));
    }

    @Test
    void findShortestPath_NoPath_ShouldThrowNoPathFoundException() {
        // Disconnect node 9 by removing edge 8-9
        costGraphService.removeEdge(8, 9);
        // Now 1 and 9 are not connected
        assertThrows(NoPathFoundException.class, () -> dijkstraService.findShortestPath(1, 9));
    }

    @Test
    void findShortestPath_NonExistentNode_ShouldThrowSalePointNotFoundException() {
        assertThrows(SalePointNotFoundException.class, () -> dijkstraService.findShortestPath(1, 999));
        assertThrows(SalePointNotFoundException.class, () -> dijkstraService.findShortestPath(999, 1));
    }

    @Test
    void findShortestPath_1to8_ShouldReturn_1_3_8() {
        // 1 -> 8: Optimal is 1->3->8 (3+10=13)
        ShortestPathDTO result = dijkstraService.findShortestPath(1, 8);

        assertEquals(3, result.path().size());
        assertEquals(1, result.path().get(0));
        assertEquals(3, result.path().get(1));
        assertEquals(8, result.path().get(2));
        assertEquals(13, result.totalCost());
    }

    @Test
    void findShortestPath_6to10_ShouldFindOptimalPath() {
        // 6 -> 10: Could be 6->4->5->10 (6+5+5=16) or 6->7->10 (32+5=37)
        ShortestPathDTO result = dijkstraService.findShortestPath(6, 10);

        assertEquals(4, result.path().size());
        assertEquals(6, result.path().get(0));
        assertEquals(4, result.path().get(1));
        assertEquals(5, result.path().get(2));
        assertEquals(10, result.path().get(3));
        assertEquals(16, result.totalCost());
    }

    @Test
    void findShortestPath_ComplexGraph_ShouldChooseOptimalNotDirect() {
        // 2 -> 5: Direct 2->5 (14) vs 2->4->5 (10+5=15) vs other paths
        // Optimal should be 2->5 direct (14)
        ShortestPathDTO result = dijkstraService.findShortestPath(2, 5);

        assertEquals(2, result.path().size());
        assertEquals(2, result.path().get(0));
        assertEquals(5, result.path().get(1));
        assertEquals(14, result.totalCost());
    }

    @Test
    void findShortestPath_ShouldIncludeSalePointNames() {
        ShortestPathDTO result = dijkstraService.findShortestPath(1, 3);

        assertEquals(result.path().size(), result.pathNames().size());
        assertEquals("CABA", result.pathNames().get(0));
        assertEquals("GBA_2", result.pathNames().get(1));
    }

    @Test
    void findShortestPath_ShouldReturnCorrectTotalCost() {
        // 1 -> 4: Direct connection with cost 11
        ShortestPathDTO result = dijkstraService.findShortestPath(1, 4);

        assertEquals(11, result.totalCost());
    }

    @Test
    void findShortestPath_AfterEdgeRemoval_ShouldRecalculate() {
        // Initially 1->2 exists
        ShortestPathDTO before = dijkstraService.findShortestPath(1, 2);
        assertEquals(2, before.totalCost());

        // Remove edge 1->2
        costGraphService.removeEdge(1, 2);

        // Now should find alternative path: 1->3->2 (3+5=8)
        ShortestPathDTO after = dijkstraService.findShortestPath(1, 2);
        assertEquals(3, after.path().size());
        assertEquals(8, after.totalCost());
    }

    @Test
    void findShortestPath_AfterEdgeAddition_ShouldUseShorterPath() {
        // Add direct edge 1->8 with cost 5 (shorter than 1->3->8 = 13)
        costGraphService.addEdge(1, 8, 5);

        ShortestPathDTO result = dijkstraService.findShortestPath(1, 8);

        assertEquals(2, result.path().size());
        assertEquals(1, result.path().get(0));
        assertEquals(8, result.path().get(1));
        assertEquals(5, result.totalCost());
    }
}
