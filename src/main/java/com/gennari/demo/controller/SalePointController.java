package com.gennari.demo.controller;

import com.gennari.demo.model.dto.SalePointDTO;
import com.gennari.demo.service.SalePointService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sale-points")
@RequiredArgsConstructor
public class SalePointController {

    private final SalePointService salePointService;

    @GetMapping
    public ResponseEntity<List<SalePointDTO>> getAllSalePoints() {
        List<SalePointDTO> salePoints = salePointService.getAllSalePoints();
        return ResponseEntity.ok(salePoints);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SalePointDTO> getSalePointById(@PathVariable Integer id) {
        SalePointDTO salePoint = salePointService.getSalePointById(id);
        return ResponseEntity.ok(salePoint);
    }

    @PostMapping
    public ResponseEntity<SalePointDTO> createSalePoint(@RequestBody SalePointDTO dto) {
        SalePointDTO created = salePointService.createSalePoint(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SalePointDTO> updateSalePoint(
            @PathVariable Integer id,
            @RequestBody SalePointDTO dto) {
        SalePointDTO updated = salePointService.updateSalePoint(id, dto.name());
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSalePoint(@PathVariable Integer id) {
        salePointService.deleteSalePoint(id);
        return ResponseEntity.noContent().build();
    }
}
