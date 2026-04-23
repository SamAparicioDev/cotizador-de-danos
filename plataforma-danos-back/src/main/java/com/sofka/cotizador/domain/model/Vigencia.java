package com.sofka.cotizador.domain.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Value Object que representa el periodo de vigencia de una cotizacion.
 * Garantiza un minimo de 30 dias de cobertura entre fechaInicio y fechaFin.
 */
public record Vigencia(LocalDate fechaInicio, LocalDate fechaFin) {

    private static final int DIAS_MINIMOS = 30;

    public Vigencia {
        Objects.requireNonNull(fechaInicio, "Fecha de inicio no puede ser nula");
        Objects.requireNonNull(fechaFin, "Fecha de fin no puede ser nula");
        long dias = ChronoUnit.DAYS.between(fechaInicio, fechaFin);
        if (dias < DIAS_MINIMOS) {
            throw new IllegalArgumentException(
                    "Vigencia debe ser de minimo " + DIAS_MINIMOS + " dias. Dias calculados: " + dias);
        }
    }

    public int diasCobertura() {
        return (int) ChronoUnit.DAYS.between(fechaInicio, fechaFin);
    }
}
