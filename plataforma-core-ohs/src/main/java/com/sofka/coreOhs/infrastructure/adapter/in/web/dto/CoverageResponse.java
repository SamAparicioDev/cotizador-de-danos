package com.sofka.coreOhs.infrastructure.adapter.in.web.dto;

import java.util.List;

/**
 * DTO de respuesta para el catálogo de coberturas.
 * SPEC-005: GET /v1/coverages
 */
public record CoverageResponse(
        String coberturaId,
        String nombre,
        String descripcion,
        boolean obligatoria,
        List<GarantiaResponse> garantias
) {
    public record GarantiaResponse(String garantiaId, String nombre) {}
}
