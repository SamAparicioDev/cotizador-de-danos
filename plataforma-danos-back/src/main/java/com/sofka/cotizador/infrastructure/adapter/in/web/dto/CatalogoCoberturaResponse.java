package com.sofka.cotizador.infrastructure.adapter.in.web.dto;

import java.util.List;

public record CatalogoCoberturaResponse(
        String coberturaId,
        String nombre,
        boolean obligatoria,
        List<GarantiaResponse> garantias
) {}
