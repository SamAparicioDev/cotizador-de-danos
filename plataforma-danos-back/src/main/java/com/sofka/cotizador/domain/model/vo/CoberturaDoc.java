package com.sofka.cotizador.domain.model.vo;

import java.math.BigDecimal;

/**
 * Value Object que representa una cobertura dentro de una ubicación.
 * Parte del agregado Cotizacion.
 */
public record CoberturaDoc(
    String claveIncendio,
    BigDecimal tasaBase,
    BigDecimal sumaAsegurada
) {}
