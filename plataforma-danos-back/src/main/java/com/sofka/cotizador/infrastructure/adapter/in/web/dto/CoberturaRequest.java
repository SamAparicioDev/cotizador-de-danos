package com.sofka.cotizador.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record CoberturaRequest(
        @NotBlank String coberturaId,
        @NotBlank String nombre,
        @NotNull BigDecimal sumaAsegurada,
        @NotNull DeducibleRequest deducible,
        BigDecimal tasaBase,
        List<String> garantias
) {}
