package com.sofka.coreOhs.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CrearFireTariffRequest(
        @NotBlank(message = "La clave de incendio es obligatoria")
        String claveIncendio,

        @NotNull(message = "La tasa base es obligatoria")
        @DecimalMin(value = "0.000001", message = "La tasa base debe ser mayor que 0")
        BigDecimal tasaBase,

        String descripcion
) {}
