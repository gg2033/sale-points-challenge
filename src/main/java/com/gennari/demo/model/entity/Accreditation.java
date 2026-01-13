package com.gennari.demo.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "accreditations", indexes = {
        @Index(name = "idx_sale_point_id", columnList = "sale_point_id"),
        @Index(name = "idx_reception_date", columnList = "reception_date")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Accreditation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "sale_point_id", nullable = false)
    private Integer salePointId;

    @Column(name = "sale_point_name", nullable = false)
    private String salePointName;

    @Column(name = "reception_date", nullable = false)
    private LocalDateTime receptionDate;
}
