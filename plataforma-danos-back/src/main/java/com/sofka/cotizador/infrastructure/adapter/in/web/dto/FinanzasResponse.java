package com.sofka.cotizador.infrastructure.adapter.in.web.dto;

import com.sofka.cotizador.domain.model.vo.DesgloseUbicacionDoc;
import com.sofka.cotizador.domain.model.vo.FinanzasDoc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Response DTO para el desglose financiero de una cotización.
 * Mapea desde FinanzasDoc del dominio.
 */
public record FinanzasResponse(
    BigDecimal primaNetaTotal,
    BigDecimal primaComercialTotal,
    BigDecimal recargoComercial,
    List<DesgloseUbicacionResponse> desgloseUbicaciones,
    Instant fechaCalculo
) {
    public static FinanzasResponse fromDomain(FinanzasDoc finanzas) {
        return new FinanzasResponse(
            finanzas.primaNetaTotal(),
            finanzas.primaComercialTotal(),
            finanzas.recargoComercial(),
            finanzas.desgloseUbicaciones().stream()
                .map(DesgloseUbicacionResponse::fromDomain)
                .collect(Collectors.toList()),
            finanzas.fechaCalculo()
        );
    }
}
