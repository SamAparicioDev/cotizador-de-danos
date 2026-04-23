package com.sofka.coreOhs.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "zone_factors")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ZoneFactorEntity {

    @Id
    @Column(name = "nivel_zona", length = 10, nullable = false)
    private String nivelZona;

    @Column(name = "factor_tev", nullable = false, precision = 8, scale = 4)
    private BigDecimal factorTev;

    @Column(name = "factor_fhm", nullable = false, precision = 8, scale = 4)
    private BigDecimal factorFhm;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
