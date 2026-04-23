package com.sofka.cotizador.domain.model.vo;

import java.math.BigDecimal;
import java.util.List;

/**
 * Value Object que representa el desglose de prima neta por ubicación.
 * Parte del agregado FinanzasDoc.
 */
public record DesgloseUbicacionDoc(
    String codigoPostal,
    BigDecimal primaNeta,
    List<DesgloseCoberturDoc> coberturas
) {}
