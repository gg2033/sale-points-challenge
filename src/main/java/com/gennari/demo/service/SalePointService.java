package com.gennari.demo.service;

import com.gennari.demo.exception.DuplicateSalePointException;
import com.gennari.demo.exception.SalePointNotFoundException;
import com.gennari.demo.model.dto.SalePointDTO;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class SalePointService {

    private final ConcurrentHashMap<Integer, String> salePointsCache = new ConcurrentHashMap<>();

    @PostConstruct
    public void initializeCache() {
        log.info("Initializing sale points cache with default data");
        salePointsCache.put(1, "CABA");
        salePointsCache.put(2, "GBA_1");
        salePointsCache.put(3, "GBA_2");
        salePointsCache.put(4, "Santa Fe");
        salePointsCache.put(5, "Córdoba");
        salePointsCache.put(6, "Misiones");
        salePointsCache.put(7, "Salta");
        salePointsCache.put(8, "Chubut");
        salePointsCache.put(9, "Santa Cruz");
        salePointsCache.put(10, "Catamarca");
        log.info("Cache initialized with {} sale points", salePointsCache.size());
    }

    public void resetCache() {
        log.info("Resetting sale points cache");
        salePointsCache.clear();
        initializeCache();
    }

    public List<SalePointDTO> getAllSalePoints() {
        return salePointsCache.entrySet().stream()
                .map(entry -> new SalePointDTO(entry.getKey(), entry.getValue()))
                .sorted((a, b) -> a.id().compareTo(b.id()))
                .toList();
    }

    public SalePointDTO getSalePointById(Integer id) {
        String name = salePointsCache.get(id);
        if (name == null) {
            throw new SalePointNotFoundException("Sale point with ID " + id + " not found");
        }
        return new SalePointDTO(id, name);
    }

    public SalePointDTO createSalePoint(SalePointDTO dto) {
        if (salePointsCache.containsKey(dto.id())) {
            throw new DuplicateSalePointException("Sale point with ID " + dto.id() + " already exists");
        }
        salePointsCache.put(dto.id(), dto.name());
        log.info("Created sale point: {}", dto);
        return dto;
    }

    public SalePointDTO updateSalePoint(Integer id, String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank");
        }
        String previousValue = salePointsCache.replace(id, name);
        if (previousValue == null) {
            throw new SalePointNotFoundException("Sale point with ID " + id + " not found");
        }
        log.info("Updated sale point {}: {} -> {}", id, previousValue, name);
        return new SalePointDTO(id, name);
    }

    public void deleteSalePoint(Integer id) {
        String removed = salePointsCache.remove(id);
        if (removed == null) {
            throw new SalePointNotFoundException("Sale point with ID " + id + " not found");
        }
        log.info("Deleted sale point {}: {}", id, removed);
    }
}
