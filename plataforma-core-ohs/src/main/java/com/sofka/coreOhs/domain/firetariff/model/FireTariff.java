package com.sofka.coreOhs.domain.firetariff.model;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Aggregate root del dominio FireTariff.
 * Representa una tarifa base de incendio por clave de cobertura.
 * claveIncendio es la clave primaria.
 * Invariante: tasaBase > 0 siempre.
 */
public class FireTariff {

    private final String claveIncendio;
    private BigDecimal tasaBase;
    private String descripcion;
    private Instant updatedAt;

    private FireTariff(String claveIncendio, BigDecimal tasaBase,
                       String descripcion, Instant updatedAt) {
        this.claveIncendio = claveIncendio;
        this.tasaBase = tasaBase;
        this.descripcion = descripcion;
        this.updatedAt = updatedAt;
    }

    /**
     * Factory method. Valida que tasaBase sea > 0.
     */
    public static FireTariff crear(String claveIncendio, BigDecimal tasaBase, String descripcion) {
        validarTasa(tasaBase);
        return new FireTariff(claveIncendio, tasaBase, descripcion, Instant.now());
    }

    /**
     * Reconstruye desde persistencia.
     */
    public static FireTariff reconstituir(String claveIncendio, BigDecimal tasaBase,
                                          String descripcion, Instant updatedAt) {
        return new FireTariff(claveIncendio, tasaBase, descripcion, updatedAt);
    }

    /**
     * Actualiza la tasa base. Valida que la nueva tasa sea > 0.
     */
    public void actualizarTasa(BigDecimal nuevaTasa, String nuevaDescripcion) {
        validarTasa(nuevaTasa);
        this.tasaBase = nuevaTasa;
        this.descripcion = nuevaDescripcion;
        this.updatedAt = Instant.now();
    }

    private static void validarTasa(BigDecimal tasa) {
        if (tasa == null || tasa.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La tasa base debe ser mayor que 0");
        }
    }

    public String getClaveIncendio() { return claveIncendio; }
    public BigDecimal getTasaBase() { return tasaBase; }
    public String getDescripcion() { return descripcion; }
    public Instant getUpdatedAt() { return updatedAt; }
}
