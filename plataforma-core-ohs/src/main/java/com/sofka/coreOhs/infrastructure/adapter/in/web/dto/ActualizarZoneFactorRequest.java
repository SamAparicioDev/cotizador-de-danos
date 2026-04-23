package com.sofka.coreOhs.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ActualizarZoneFactorRequest(
        @NotNull(message = "El factor TEV es obligatorio")
        @DecimalMin(value = "0.0001", message = "El factor TEV debe ser mayor que 0")
        BigDecimal factorTev,

        @NotNull(message = "El factor FHM es obligatorio")
        @DecimalMin(value = "0.0001", message = "El factor FHM debe ser mayor que 0")
        BigDecimal factorFhm
) {}
