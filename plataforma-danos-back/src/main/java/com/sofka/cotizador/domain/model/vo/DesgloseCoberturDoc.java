package com.sofka.cotizador.domain.model.vo;

import java.math.BigDecimal;

/**
 * Value Object que representa el desglose de prima por cobertura.
 * Parte del agregado FinanzasDoc.
 */
public record DesgloseCoberturDoc(
    String claveIncendio,
    BigDecimal tasaBase,
    BigDecimal sumaAsegurada,
    BigDecimal prima
) {}
