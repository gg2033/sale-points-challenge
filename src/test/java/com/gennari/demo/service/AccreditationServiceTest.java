package com.gennari.demo.service;

import com.gennari.demo.exception.SalePointNotFoundException;
import com.gennari.demo.model.dto.AccreditationRequest;
import com.gennari.demo.model.dto.AccreditationResponse;
import com.gennari.demo.model.dto.SalePointDTO;
import com.gennari.demo.model.entity.Accreditation;
import com.gennari.demo.repository.AccreditationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AccreditationServiceTest {

    @Mock
    private AccreditationRepository accreditationRepository;

    @Mock
    private SalePointService salePointService;

    @InjectMocks
    private AccreditationService accreditationService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createAccreditation_WhenValidRequest_ShouldSaveAndEnrich() {
        // Given
        AccreditationRequest request = new AccreditationRequest(
                new BigDecimal("1000.50"), 1
        );
        SalePointDTO salePoint = new SalePointDTO(1, "CABA");

        Accreditation savedAccreditation = Accreditation.builder()
                .id(1L)
                .amount(new BigDecimal("1000.50"))
                .salePointId(1)
                .salePointName("CABA")
                .receptionDate(LocalDateTime.now())
                .build();

        when(salePointService.getSalePointById(1)).thenReturn(salePoint);
        when(accreditationRepository.save(any(Accreditation.class))).thenReturn(savedAccreditation);

        // When
        AccreditationResponse response = accreditationService.createAccreditation(request);

        // Then
        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals(new BigDecimal("1000.50"), response.amount());
        assertEquals(1, response.salePointId());
        assertEquals("CABA", response.salePointName());
        assertNotNull(response.receptionDate());

        // Verify enrichment
        ArgumentCaptor<Accreditation> captor = ArgumentCaptor.forClass(Accreditation.class);
        verify(accreditationRepository).save(captor.capture());
        Accreditation captured = captor.getValue();
        assertEquals("CABA", captured.getSalePointName());
        assertNotNull(captured.getReceptionDate());
    }

    @Test
    void createAccreditation_WhenSalePointNotFound_ShouldThrowException() {
        // Given
        AccreditationRequest request = new AccreditationRequest(
                new BigDecimal("500"), 999
        );
        when(salePointService.getSalePointById(999))
                .thenThrow(new SalePointNotFoundException("Sale point with ID 999 not found"));

        // When & Then
        assertThrows(SalePointNotFoundException.class, () ->
                accreditationService.createAccreditation(request)
        );
        verify(accreditationRepository, never()).save(any());
    }

    @Test
    void createAccreditation_WhenNegativeAmount_ShouldThrowException() {
        // Given & When & Then
        assertThrows(IllegalArgumentException.class, () ->
                new AccreditationRequest(new BigDecimal("-50"), 1)
        );
    }

    @Test
    void createAccreditation_WhenZeroAmount_ShouldThrowException() {
        // Given & When & Then
        assertThrows(IllegalArgumentException.class, () ->
                new AccreditationRequest(BigDecimal.ZERO, 1)
        );
    }

    @Test
    void getAllAccreditations_WhenMultiple_ShouldReturnSortedByDate() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        Accreditation acc1 = Accreditation.builder()
                .id(1L)
                .amount(new BigDecimal("100"))
                .salePointId(1)
                .salePointName("CABA")
                .receptionDate(now.minusDays(2))
                .build();
        Accreditation acc2 = Accreditation.builder()
                .id(2L)
                .amount(new BigDecimal("200"))
                .salePointId(2)
                .salePointName("GBA_1")
                .receptionDate(now.minusDays(1))
                .build();
        Accreditation acc3 = Accreditation.builder()
                .id(3L)
                .amount(new BigDecimal("300"))
                .salePointId(3)
                .salePointName("GBA_2")
                .receptionDate(now)
                .build();

        when(accreditationRepository.findAllByOrderByReceptionDateDesc())
                .thenReturn(List.of(acc3, acc2, acc1));

        // When
        List<AccreditationResponse> responses = accreditationService.getAllAccreditations();

        // Then
        assertEquals(3, responses.size());
        assertEquals(3L, responses.get(0).id());
        assertEquals(2L, responses.get(1).id());
        assertEquals(1L, responses.get(2).id());
    }

    @Test
    void getAccreditationsBySalePoint_WhenExists_ShouldReturnFiltered() {
        // Given
        SalePointDTO salePoint = new SalePointDTO(1, "CABA");
        Accreditation acc1 = Accreditation.builder()
                .id(1L)
                .amount(new BigDecimal("100"))
                .salePointId(1)
                .salePointName("CABA")
                .receptionDate(LocalDateTime.now())
                .build();
        Accreditation acc2 = Accreditation.builder()
                .id(2L)
                .amount(new BigDecimal("200"))
                .salePointId(1)
                .salePointName("CABA")
                .receptionDate(LocalDateTime.now().minusHours(1))
                .build();

        when(salePointService.getSalePointById(1)).thenReturn(salePoint);
        when(accreditationRepository.findBySalePointIdOrderByReceptionDateDesc(1))
                .thenReturn(List.of(acc1, acc2));

        // When
        List<AccreditationResponse> responses = accreditationService.getAccreditationsBySalePoint(1);

        // Then
        assertEquals(2, responses.size());
        assertTrue(responses.stream().allMatch(r -> r.salePointId().equals(1)));
        assertTrue(responses.stream().allMatch(r -> r.salePointName().equals("CABA")));
    }

    @Test
    void getAccreditationsBySalePoint_WhenSalePointNotFound_ShouldThrowException() {
        // Given
        when(salePointService.getSalePointById(999))
                .thenThrow(new SalePointNotFoundException("Sale point with ID 999 not found"));

        // When & Then
        assertThrows(SalePointNotFoundException.class, () ->
                accreditationService.getAccreditationsBySalePoint(999)
        );
        verify(accreditationRepository, never()).findBySalePointIdOrderByReceptionDateDesc(anyInt());
    }
}
