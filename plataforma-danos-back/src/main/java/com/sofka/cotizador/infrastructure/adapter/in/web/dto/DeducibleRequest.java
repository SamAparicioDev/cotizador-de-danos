package com.sofka.cotizador.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record DeducibleRequest(
        @NotNull String tipo,
        @NotNull BigDecimal valor
) {}
