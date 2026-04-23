package com.sofka.cotizador.domain.model.vo;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Value Object que representa el desglose financiero de una cotización.
 * Inmutable, sin dependencias de Spring/JPA.
 * Se almacena en columna JSONB finanzas de tabla cotizaciones.
 */
public record FinanzasDoc(
    BigDecimal primaNetaTotal,
    BigDecimal primaComercialTotal,
    BigDecimal recargoComercial,
    List<DesgloseUbicacionDoc> desgloseUbicaciones,
    Instant fechaCalculo
) {
    public FinanzasDoc {
        Objects.requireNonNull(primaNetaTotal, "primaNetaTotal no puede ser nulo");
        Objects.requireNonNull(primaComercialTotal, "primaComercialTotal no puede ser nulo");
        Objects.requireNonNull(recargoComercial, "recargoComercial no puede ser nulo");
        Objects.requireNonNull(desgloseUbicaciones, "desgloseUbicaciones no puede ser nulo");
        Objects.requireNonNull(fechaCalculo, "fechaCalculo no puede ser nulo");
    }

    /**
     * Factory method para crear FinanzasDoc.
     * Calcula automáticamente prima comercial como prima_neta × recargo.
     */
    public static FinanzasDoc crear(
            BigDecimal primaNetaTotal,
            BigDecimal recargoComercial,
            List<DesgloseUbicacionDoc> desgloseUbicaciones) {
        
        BigDecimal primaComercial = primaNetaTotal.multiply(recargoComercial);
        
        return new FinanzasDoc(
            primaNetaTotal,
            primaComercial,
            recargoComercial,
            desgloseUbicaciones,
            Instant.now()
        );
    }
}
