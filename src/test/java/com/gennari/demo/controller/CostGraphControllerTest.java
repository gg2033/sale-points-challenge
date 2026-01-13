package com.gennari.demo.controller;

import com.gennari.demo.model.dto.CostDTO;
import com.gennari.demo.model.dto.NeighborDTO;
import com.gennari.demo.model.dto.ShortestPathDTO;
import com.gennari.demo.service.CostGraphService;
import com.gennari.demo.service.SalePointService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CostGraphControllerTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private SalePointService salePointService;

    @Autowired
    private CostGraphService costGraphService;

    @BeforeEach
    void setUp() {
        // Reset state before each test to avoid interference from other tests
        salePointService.resetCache();
        costGraphService.resetGraph();
    }

    @Test
    void addCost_WhenValid_ShouldReturn201() {
        CostDTO newCost = new CostDTO(1, 5, 20);
        ResponseEntity<CostDTO> response = restTemplate.postForEntity(
                "/api/costs", newCost, CostDTO.class);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().salePointIdA());
        assertEquals(5, response.getBody().salePointIdB());
        assertEquals(20, response.getBody().cost());
    }

    @Test
    void addCost_WhenNegativeCost_ShouldReturn400() {
        CostDTO invalidCost = new CostDTO(1, 2, -5);
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/costs", invalidCost, String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void removeCost_WhenExists_ShouldReturn204() {
        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/costs?salePointIdA=8&salePointIdB=9",
                org.springframework.http.HttpMethod.DELETE,
                null,
                Void.class);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }

    @Test
    void getNeighbors_ShouldReturn200WithNeighborList() {
        ResponseEntity<NeighborDTO[]> response = restTemplate.getForEntity(
                "/api/costs/1/neighbors", NeighborDTO[].class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().length > 0);

        // Verify structure
        NeighborDTO firstNeighbor = response.getBody()[0];
        assertNotNull(firstNeighbor.id());
        assertNotNull(firstNeighbor.name());
        assertNotNull(firstNeighbor.cost());
    }

    @Test
    void getNeighbors_WhenNodeNotExists_ShouldReturn404() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/costs/999/neighbors", String.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void getShortestPath_WhenPathExists_ShouldReturn200WithPath() {
        ResponseEntity<ShortestPathDTO> response = restTemplate.getForEntity(
                "/api/costs/shortest-path?from=1&to=5", ShortestPathDTO.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        ShortestPathDTO result = response.getBody();
        assertNotNull(result.path());
        assertNotNull(result.pathNames());
        assertNotNull(result.totalCost());

        assertFalse(result.path().isEmpty());
        assertEquals(result.path().size(), result.pathNames().size());
        assertEquals(1, result.path().get(0));
        assertEquals(5, result.path().get(result.path().size() - 1));
    }

    @Test
    void getShortestPath_WhenNoPath_ShouldReturn422() {
        // First, disconnect node 9 from the graph by removing edge 8-9
        restTemplate.exchange(
                "/api/costs?salePointIdA=8&salePointIdB=9",
                org.springframework.http.HttpMethod.DELETE,
                null,
                Void.class);

        // Now 1 and 9 are disconnected
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/costs/shortest-path?from=1&to=9", String.class);

        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, response.getStatusCode());
    }

    @Test
    void getShortestPath_WhenNodeNotExists_ShouldReturn404() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/costs/shortest-path?from=1&to=999", String.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void getShortestPath_SameNode_ShouldReturn200WithZeroCost() {
        ResponseEntity<ShortestPathDTO> response = restTemplate.getForEntity(
                "/api/costs/shortest-path?from=1&to=1", ShortestPathDTO.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(0, response.getBody().totalCost());
        assertEquals(1, response.getBody().path().size());
    }
}
