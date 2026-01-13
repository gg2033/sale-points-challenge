package com.gennari.demo.controller;

import com.gennari.demo.model.dto.SalePointDTO;
import com.gennari.demo.service.CostGraphService;
import com.gennari.demo.service.SalePointService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SalePointControllerTest {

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
    void getAllSalePoints_ShouldReturn200WithList() {
        ResponseEntity<SalePointDTO[]> response = restTemplate.getForEntity(
                "/api/sale-points", SalePointDTO[].class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10, response.getBody().length);
    }

    @Test
    void createSalePoint_WhenValid_ShouldReturn201() {
        SalePointDTO newPoint = new SalePointDTO(100, "Test City");
        ResponseEntity<SalePointDTO> response = restTemplate.postForEntity(
                "/api/sale-points", newPoint, SalePointDTO.class);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(100, response.getBody().id());
    }

    @Test
    void deleteSalePoint_WhenExists_ShouldReturn204() {
        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/sale-points/10", HttpMethod.DELETE, null, Void.class);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }
}
