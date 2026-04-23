package com.sofka.cotizador.domain.model.vo;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Value Object que representa los factores de zona obtenidos desde plataforma-core-ohs.
 * Inmutable, usado en el cálculo de prima neta.
 */
public record ZoneFactor(
    String nivelZona,
    BigDecimal factorTEV,
    BigDecimal factorFHM
) {
    public ZoneFactor {
        Objects.requireNonNull(nivelZona, "nivelZona no puede ser nulo");
        Objects.requireNonNull(factorTEV, "factorTEV no puede ser nulo");
        Objects.requireNonNull(factorFHM, "factorFHM no puede ser nulo");
    }
}
