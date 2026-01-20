package com.gennari.demo.service;

import com.gennari.demo.exception.DuplicateSalePointException;
import com.gennari.demo.exception.SalePointNotFoundException;
import com.gennari.demo.model.dto.SalePointDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;

class SalePointServiceTest {

    private SalePointService service;

    @BeforeEach
    void setUp() {
        service = new SalePointService();
        service.initializeCache();
    }

    @Test
    void initializeCache_ShouldLoad10SalePoints() {
        List<SalePointDTO> salePoints = service.getAllSalePoints();
        assertEquals(10, salePoints.size());
    }

    @Test
    void getAllSalePoints_ShouldReturnSortedList() {
        List<SalePointDTO> salePoints = service.getAllSalePoints();
        assertEquals(1, salePoints.get(0).id());
        assertEquals("CABA", salePoints.get(0).name());
    }

    @Test
    void getSalePointById_WhenExists_ShouldReturnSalePoint() {
        SalePointDTO salePoint = service.getSalePointById(1);
        assertEquals("CABA", salePoint.name());
    }

    @Test
    void getSalePointById_WhenNotExists_ShouldThrowException() {
        assertThrows(SalePointNotFoundException.class, () -> service.getSalePointById(999));
    }

    @Test
    void createSalePoint_WhenNew_ShouldAddToCache() {
        SalePointDTO newPoint = new SalePointDTO(11, "Mendoza");
        SalePointDTO created = service.createSalePoint(newPoint);

        assertEquals(11, created.id());
        assertEquals("Mendoza", created.name());
        assertEquals(11, service.getAllSalePoints().size());
    }

    @Test
    void createSalePoint_WhenDuplicate_ShouldThrowException() {
        SalePointDTO duplicate = new SalePointDTO(1, "Duplicate");
        assertThrows(DuplicateSalePointException.class, () -> service.createSalePoint(duplicate));
    }

    @Test
    void updateSalePoint_WhenExists_ShouldUpdateName() {
        SalePointDTO updated = service.updateSalePoint(1, "New CABA");
        assertEquals("New CABA", updated.name());
        assertEquals("New CABA", service.getSalePointById(1).name());
    }

    @Test
    void updateSalePoint_WhenNotExists_ShouldThrowException() {
        assertThrows(SalePointNotFoundException.class, () -> service.updateSalePoint(999, "Test"));
    }

    @Test
    void updateSalePoint_WhenBlankName_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> service.updateSalePoint(1, ""));
    }

    @Test
    void deleteSalePoint_WhenExists_ShouldRemoveFromCache() {
        service.deleteSalePoint(1);
        assertEquals(9, service.getAllSalePoints().size());
        assertThrows(SalePointNotFoundException.class, () -> service.getSalePointById(1));
    }

    @Test
    void deleteSalePoint_WhenNotExists_ShouldThrowException() {
        assertThrows(SalePointNotFoundException.class, () -> service.deleteSalePoint(999));
    }

    @Test
    void concurrentReads_ShouldBeThreadSafeWithVirtualThreads() throws Exception {
        ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
        ConcurrentLinkedQueue<SalePointDTO> results = new ConcurrentLinkedQueue<>();

        try (executor) {
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < 50; i++) {
                futures.add(executor.submit(() -> results.add(service.getSalePointById(1))));
            }
            for (Future<?> future : futures) {
                future.get();
            }
        }

        assertEquals(50, results.size());
        assertTrue(results.stream().allMatch(dto -> "CABA".equals(dto.name())));
    }
}
