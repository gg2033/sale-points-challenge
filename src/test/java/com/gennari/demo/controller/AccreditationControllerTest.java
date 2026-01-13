package com.gennari.demo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gennari.demo.model.dto.AccreditationRequest;
import com.gennari.demo.model.entity.Accreditation;
import com.gennari.demo.repository.AccreditationRepository;
import com.gennari.demo.service.SalePointService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class AccreditationControllerTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("test_salepoints")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
        registry.add("spring.jpa.database-platform", () -> "org.hibernate.dialect.PostgreSQLDialect");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AccreditationRepository accreditationRepository;

    @Autowired
    private SalePointService salePointService;

    @BeforeEach
    void setUp() {
        accreditationRepository.deleteAll();
        // Ensure sale points are initialized
        salePointService.getAllSalePoints();
    }

    @Test
    void postAccreditation_WhenValid_ShouldReturn201() throws Exception {
        // Given
        AccreditationRequest request = new AccreditationRequest(
                new BigDecimal("1000.50"), 1
        );

        // When & Then
        mockMvc.perform(post("/api/accreditations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.amount").value(1000.50))
                .andExpect(jsonPath("$.salePointId").value(1))
                .andExpect(jsonPath("$.salePointName").value("CABA"))
                .andExpect(jsonPath("$.receptionDate").exists());
    }

    @Test
    void postAccreditation_WhenSalePointNotFound_ShouldReturn404() throws Exception {
        // Given
        AccreditationRequest request = new AccreditationRequest(
                new BigDecimal("500"), 999
        );

        // When & Then
        mockMvc.perform(post("/api/accreditations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value(containsString("999")));
    }

    @Test
    void postAccreditation_WhenNegativeAmount_ShouldReturn400() throws Exception {
        // Given - Create request manually as JSON to bypass DTO validation
        String invalidRequest = """
                {
                    "amount": -100,
                    "salePointId": 1
                }
                """;

        // When & Then
        mockMvc.perform(post("/api/accreditations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void getAccreditations_WhenMultiple_ShouldReturn200WithList() throws Exception {
        // Given - Create test data
        Accreditation acc1 = Accreditation.builder()
                .amount(new BigDecimal("100"))
                .salePointId(1)
                .salePointName("CABA")
                .receptionDate(LocalDateTime.now().minusDays(1))
                .build();
        Accreditation acc2 = Accreditation.builder()
                .amount(new BigDecimal("200"))
                .salePointId(2)
                .salePointName("GBA_1")
                .receptionDate(LocalDateTime.now())
                .build();
        Accreditation acc3 = Accreditation.builder()
                .amount(new BigDecimal("300"))
                .salePointId(3)
                .salePointName("GBA_2")
                .receptionDate(LocalDateTime.now().plusHours(1))
                .build();

        accreditationRepository.save(acc1);
        accreditationRepository.save(acc2);
        accreditationRepository.save(acc3);

        // When & Then
        mockMvc.perform(get("/api/accreditations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].salePointId").value(3))
                .andExpect(jsonPath("$[1].salePointId").value(2))
                .andExpect(jsonPath("$[2].salePointId").value(1));
    }

    @Test
    void getAccreditationsBySalePoint_WhenExists_ShouldReturn200() throws Exception {
        // Given
        Accreditation acc1 = Accreditation.builder()
                .amount(new BigDecimal("100"))
                .salePointId(1)
                .salePointName("CABA")
                .receptionDate(LocalDateTime.now())
                .build();
        Accreditation acc2 = Accreditation.builder()
                .amount(new BigDecimal("200"))
                .salePointId(1)
                .salePointName("CABA")
                .receptionDate(LocalDateTime.now().minusHours(1))
                .build();
        Accreditation acc3 = Accreditation.builder()
                .amount(new BigDecimal("300"))
                .salePointId(2)
                .salePointName("GBA_1")
                .receptionDate(LocalDateTime.now())
                .build();

        accreditationRepository.save(acc1);
        accreditationRepository.save(acc2);
        accreditationRepository.save(acc3);

        // When & Then
        mockMvc.perform(get("/api/accreditations/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].salePointId", everyItem(is(1))))
                .andExpect(jsonPath("$[*].salePointName", everyItem(is("CABA"))));
    }

    @Test
    void getAccreditationsBySalePoint_WhenNotFound_ShouldReturn404() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/accreditations/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value(containsString("999")));
    }
}
