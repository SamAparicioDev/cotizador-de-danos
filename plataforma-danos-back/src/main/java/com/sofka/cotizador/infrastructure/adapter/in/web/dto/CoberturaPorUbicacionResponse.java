package com.sofka.cotizador.infrastructure.adapter.in.web.dto;

import java.math.BigDecimal;
import java.util.List;

public record CoberturaPorUbicacionResponse(
        String ubicacionId,
        List<CoberturaItemResponse> coberturas
) {
    public record CoberturaItemResponse(
            String coberturaId,
            String nombre,
            BigDecimal sumaAsegurada,
            DeducibleResponse deducible,
            BigDecimal tasaBase,
            List<String> garantias
    ) {}

    public record DeducibleResponse(String tipo, BigDecimal valor) {}
}
