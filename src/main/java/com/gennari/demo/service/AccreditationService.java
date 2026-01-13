package com.gennari.demo.service;

import com.gennari.demo.model.dto.AccreditationRequest;
import com.gennari.demo.model.dto.AccreditationResponse;
import com.gennari.demo.model.dto.SalePointDTO;
import com.gennari.demo.model.entity.Accreditation;
import com.gennari.demo.repository.AccreditationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class AccreditationService {

    private final AccreditationRepository accreditationRepository;
    private final SalePointService salePointService;

    @Transactional
    public AccreditationResponse createAccreditation(AccreditationRequest request) {
        log.info("Creating accreditation for sale point {} with amount {}",
                request.salePointId(), request.amount());

        // Validate sale point exists and get name
        SalePointDTO salePoint = salePointService.getSalePointById(request.salePointId());

        // Create and enrich entity
        Accreditation accreditation = Accreditation.builder()
                .amount(request.amount())
                .salePointId(request.salePointId())
                .salePointName(salePoint.name())
                .receptionDate(LocalDateTime.now())
                .build();

        // Persist to database
        Accreditation saved = accreditationRepository.save(accreditation);

        log.info("Created accreditation with ID {} for sale point {} ({})",
                saved.getId(), saved.getSalePointId(), saved.getSalePointName());

        return mapToResponse(saved);
    }

    public List<AccreditationResponse> getAllAccreditations() {
        log.info("Retrieving all accreditations");
        List<Accreditation> accreditations = accreditationRepository.findAllByOrderByReceptionDateDesc();
        return accreditations.stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<AccreditationResponse> getAccreditationsBySalePoint(Integer salePointId) {
        // Validate sale point exists
        salePointService.getSalePointById(salePointId);

        log.info("Retrieving accreditations for sale point ID: {}", salePointId);
        List<Accreditation> accreditations = accreditationRepository.findBySalePointIdOrderByReceptionDateDesc(salePointId);

        return accreditations.stream()
                .map(this::mapToResponse)
                .toList();
    }

    private AccreditationResponse mapToResponse(Accreditation accreditation) {
        return new AccreditationResponse(
                accreditation.getId(),
                accreditation.getAmount(),
                accreditation.getSalePointId(),
                accreditation.getSalePointName(),
                accreditation.getReceptionDate()
        );
    }
}
