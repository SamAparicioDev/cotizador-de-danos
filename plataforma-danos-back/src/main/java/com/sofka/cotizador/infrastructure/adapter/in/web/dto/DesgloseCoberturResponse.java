package com.sofka.cotizador.infrastructure.adapter.in.web.dto;

import com.sofka.cotizador.domain.model.vo.DesgloseCoberturDoc;

import java.math.BigDecimal;

/**
 * Response DTO para el desglose de prima por cobertura.
 */
public record DesgloseCoberturResponse(
    String claveIncendio,
    BigDecimal tasaBase,
    BigDecimal sumaAsegurada,
    BigDecimal prima
) {
    public static DesgloseCoberturResponse fromDomain(DesgloseCoberturDoc doc) {
        return new DesgloseCoberturResponse(
            doc.claveIncendio(),
            doc.tasaBase(),
            doc.sumaAsegurada(),
            doc.prima()
        );
    }
}
