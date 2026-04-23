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
@Table(name = "fire_tariffs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FireTariffEntity {

    @Id
    @Column(name = "clave_incendio", length = 20, nullable = false)
    private String claveIncendio;

    @Column(name = "tasa_base", nullable = false, precision = 10, scale = 6)
    private BigDecimal tasaBase;

    @Column(name = "descripcion")
    private String descripcion;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
