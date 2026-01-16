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

/**
 * Service handling accreditation transactions with enrichment and persistence.
 *
 * <h2>Enrichment Process</h2>
 * <p>Incoming accreditation requests are enriched with:</p>
 * <ol>
 *   <li><b>Reception timestamp</b>: Server time when the request was received</li>
 *   <li><b>Sale point name</b>: Looked up from the in-memory cache</li>
 * </ol>
 *
 * <h2>Persistence</h2>
 * <p>Enriched accreditations are persisted to PostgreSQL via JPA.
 * The sale point name is denormalized for query efficiency.</p>
 *
 * <h2>Transaction Management</h2>
 * <p>Create operations are wrapped in {@link Transactional} to ensure
 * atomicity of the enrichment and persistence steps.</p>
 *
 * @author Gustavo Gennari
 * @version 1.0
 * @see AccreditationRepository
 * @see Accreditation
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AccreditationService {

    private final AccreditationRepository accreditationRepository;
    private final SalePointService salePointService;

    /**
     * Creates a new accreditation by enriching and persisting the request.
     *
     * <h3>Process Flow</h3>
     * <ol>
     *   <li>Validate sale point exists in cache</li>
     *   <li>Enrich with reception timestamp (server time)</li>
     *   <li>Enrich with sale point name from cache</li>
     *   <li>Build entity using Lombok @Builder</li>
     *   <li>Persist to PostgreSQL</li>
     *   <li>Map to response DTO</li>
     * </ol>
     *
     * @param request the accreditation request (amount and sale point ID)
     * @return the enriched accreditation response with generated ID
     * @throws com.gennari.demo.exception.SalePointNotFoundException if the sale point does not exist in cache
     */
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

    /**
     * Retrieves all accreditations ordered by reception date descending.
     *
     * @return list of all accreditations, most recent first
     */
    public List<AccreditationResponse> getAllAccreditations() {
        log.info("Retrieving all accreditations");
        List<Accreditation> accreditations = accreditationRepository.findAllByOrderByReceptionDateDesc();
        return accreditations.stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Retrieves accreditations for a specific sale point.
     *
     * @param salePointId the sale point ID to filter by
     * @return list of accreditations for the sale point, most recent first
     * @throws com.gennari.demo.exception.SalePointNotFoundException if the sale point does not exist
     */
    public List<AccreditationResponse> getAccreditationsBySalePoint(Integer salePointId) {
        // Validate sale point exists
        salePointService.getSalePointById(salePointId);

        log.info("Retrieving accreditations for sale point ID: {}", salePointId);
        List<Accreditation> accreditations = accreditationRepository.findBySalePointIdOrderByReceptionDateDesc(salePointId);

        return accreditations.stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Maps an Accreditation entity to an AccreditationResponse DTO.
     *
     * @param accreditation the entity to map
     * @return the response DTO
     */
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
