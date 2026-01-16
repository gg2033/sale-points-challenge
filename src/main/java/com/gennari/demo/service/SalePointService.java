package com.gennari.demo.service;

import com.gennari.demo.exception.DuplicateSalePointException;
import com.gennari.demo.exception.SalePointNotFoundException;
import com.gennari.demo.model.dto.SalePointDTO;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service managing the in-memory cache of sale point locations.
 *
 * <h2>Cache Implementation</h2>
 * <p>Uses {@link ConcurrentHashMap} for thread-safe CRUD operations.
 * The cache stores sale point ID to name mappings.</p>
 *
 * <h2>Thread Safety</h2>
 * <p>All operations are atomic and thread-safe:</p>
 * <ul>
 *   <li>{@code get()} - Read operation, always consistent</li>
 *   <li>{@code put()} - Atomic insert/update</li>
 *   <li>{@code replace()} - Atomic conditional update</li>
 *   <li>{@code remove()} - Atomic deletion</li>
 * </ul>
 *
 * <h2>Initial Data</h2>
 * <p>Initialized with 10 predefined sale points representing Argentine locations.</p>
 *
 * @author Gustavo Gennari
 * @version 1.0
 * @see SalePointDTO
 */
@Slf4j
@Service
public class SalePointService {

    /** Thread-safe cache: sale point ID -> sale point name. */
    private final ConcurrentHashMap<Integer, String> salePointsCache = new ConcurrentHashMap<>();

    /**
     * Initializes the cache with default sale point data.
     *
     * <p>Called automatically by Spring after bean construction.
     * Populates the cache with 10 predefined sale points:</p>
     * <ul>
     *   <li>1 - CABA</li>
     *   <li>2 - GBA_1</li>
     *   <li>3 - GBA_2</li>
     *   <li>4 - Santa Fe</li>
     *   <li>5 - Cordoba</li>
     *   <li>6 - Misiones</li>
     *   <li>7 - Salta</li>
     *   <li>8 - Chubut</li>
     *   <li>9 - Santa Cruz</li>
     *   <li>10 - Catamarca</li>
     * </ul>
     */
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

    /**
     * Clears and reinitializes the cache to default state.
     *
     * <p>Useful for testing scenarios where a fresh cache state is needed.</p>
     */
    public void resetCache() {
        log.info("Resetting sale points cache");
        salePointsCache.clear();
        initializeCache();
    }

    /**
     * Retrieves all sale points from the cache.
     *
     * @return immutable list of all sale points sorted by ID ascending
     */
    public List<SalePointDTO> getAllSalePoints() {
        return salePointsCache.entrySet().stream()
                .map(entry -> new SalePointDTO(entry.getKey(), entry.getValue()))
                .sorted((a, b) -> a.id().compareTo(b.id()))
                .toList();
    }

    /**
     * Retrieves a sale point by its unique identifier.
     *
     * @param id the sale point ID to look up
     * @return the sale point DTO
     * @throws SalePointNotFoundException if no sale point exists with the given ID
     */
    public SalePointDTO getSalePointById(Integer id) {
        String name = salePointsCache.get(id);
        if (name == null) {
            throw new SalePointNotFoundException("Sale point with ID " + id + " not found");
        }
        return new SalePointDTO(id, name);
    }

    /**
     * Creates a new sale point in the cache.
     *
     * @param dto the sale point data (ID and name)
     * @return the created sale point DTO
     * @throws DuplicateSalePointException if a sale point with the given ID already exists
     */
    public SalePointDTO createSalePoint(SalePointDTO dto) {
        if (salePointsCache.containsKey(dto.id())) {
            throw new DuplicateSalePointException("Sale point with ID " + dto.id() + " already exists");
        }
        salePointsCache.put(dto.id(), dto.name());
        log.info("Created sale point: {}", dto);
        return dto;
    }

    /**
     * Updates the name of an existing sale point.
     *
     * <p>Uses {@link ConcurrentHashMap#replace(Object, Object)} for atomic
     * conditional update - only succeeds if the key exists.</p>
     *
     * @param id   the sale point ID to update
     * @param name the new name (must not be blank)
     * @return the updated sale point DTO
     * @throws SalePointNotFoundException if no sale point exists with the given ID
     * @throws IllegalArgumentException   if name is null or blank
     */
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

    /**
     * Deletes a sale point from the cache.
     *
     * @param id the sale point ID to delete
     * @throws SalePointNotFoundException if no sale point exists with the given ID
     */
    public void deleteSalePoint(Integer id) {
        String removed = salePointsCache.remove(id);
        if (removed == null) {
            throw new SalePointNotFoundException("Sale point with ID " + id + " not found");
        }
        log.info("Deleted sale point {}: {}", id, removed);
    }
}
