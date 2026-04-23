package com.sofka.coreOhs.domain.zonefactor.model;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Aggregate root del dominio ZoneFactor.
 * Representa los factores de zona (TEV y FHM) usados en calculo de primas.
 * nivelZona es la clave primaria (valores tipicos: "A".."L").
 * Invariante: factorTEV > 0 y factorFHM > 0 siempre.
 */
public class ZoneFactor {

    private final String nivelZona;
    private BigDecimal factorTEV;
    private BigDecimal factorFHM;
    private Instant updatedAt;

    private ZoneFactor(String nivelZona, BigDecimal factorTEV,
                       BigDecimal factorFHM, Instant updatedAt) {
        this.nivelZona = nivelZona;
        this.factorTEV = factorTEV;
        this.factorFHM = factorFHM;
        this.updatedAt = updatedAt;
    }

    /**
     * Factory method. Valida que ambos factores sean > 0.
     */
    public static ZoneFactor crear(String nivelZona, BigDecimal factorTEV, BigDecimal factorFHM) {
        validarFactores(factorTEV, factorFHM);
        return new ZoneFactor(nivelZona, factorTEV, factorFHM, Instant.now());
    }

    /**
     * Reconstruye desde persistencia.
     */
    public static ZoneFactor reconstituir(String nivelZona, BigDecimal factorTEV,
                                          BigDecimal factorFHM, Instant updatedAt) {
        return new ZoneFactor(nivelZona, factorTEV, factorFHM, updatedAt);
    }

    /**
     * Actualiza los factores de zona. Valida que los nuevos valores sean > 0.
     */
    public void actualizar(BigDecimal nuevoTEV, BigDecimal nuevoFHM) {
        validarFactores(nuevoTEV, nuevoFHM);
        this.factorTEV = nuevoTEV;
        this.factorFHM = nuevoFHM;
        this.updatedAt = Instant.now();
    }

    private static void validarFactores(BigDecimal tev, BigDecimal fhm) {
        if (tev == null || tev.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("factorTEV debe ser mayor que 0");
        }
        if (fhm == null || fhm.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("factorFHM debe ser mayor que 0");
        }
    }

    public String getNivelZona() { return nivelZona; }
    public BigDecimal getFactorTEV() { return factorTEV; }
    public BigDecimal getFactorFHM() { return factorFHM; }
    public Instant getUpdatedAt() { return updatedAt; }
}
