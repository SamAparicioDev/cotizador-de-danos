package com.sofka.cotizador.infrastructure.adapter.in.web.dto;

import com.sofka.cotizador.domain.model.vo.DesgloseUbicacionDoc;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Response DTO para el desglose de prima por ubicación.
 */
public record DesgloseUbicacionResponse(
    String codigoPostal,
    BigDecimal primaNeta,
    List<DesgloseCoberturResponse> coberturas
) {
    public static DesgloseUbicacionResponse fromDomain(DesgloseUbicacionDoc doc) {
        return new DesgloseUbicacionResponse(
            doc.codigoPostal(),
            doc.primaNeta(),
            doc.coberturas().stream()
                .map(DesgloseCoberturResponse::fromDomain)
                .collect(Collectors.toList())
        );
    }
}
