package com.gennari.demo.controller;

import com.gennari.demo.model.dto.AccreditationRequest;
import com.gennari.demo.model.dto.AccreditationResponse;
import com.gennari.demo.service.AccreditationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accreditations")
@RequiredArgsConstructor
public class AccreditationController {

    private final AccreditationService accreditationService;

    @PostMapping
    public ResponseEntity<AccreditationResponse> createAccreditation(@RequestBody AccreditationRequest request) {
        AccreditationResponse response = accreditationService.createAccreditation(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<AccreditationResponse>> getAllAccreditations() {
        List<AccreditationResponse> accreditations = accreditationService.getAllAccreditations();
        return ResponseEntity.ok(accreditations);
    }

    @GetMapping("/{salePointId}")
    public ResponseEntity<List<AccreditationResponse>> getAccreditationsBySalePoint(
            @PathVariable Integer salePointId) {
        List<AccreditationResponse> accreditations = accreditationService.getAccreditationsBySalePoint(salePointId);
        return ResponseEntity.ok(accreditations);
    }
}
