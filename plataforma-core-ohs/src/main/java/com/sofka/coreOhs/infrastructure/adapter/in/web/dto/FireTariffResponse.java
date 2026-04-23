package com.sofka.coreOhs.infrastructure.adapter.in.web.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record FireTariffResponse(
        String claveIncendio,
        BigDecimal tasaBase,
        String descripcion,
        Instant updatedAt
) {}
