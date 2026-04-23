package com.sofka.coreOhs.infrastructure.adapter.in.web.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record ZoneFactorResponse(
        String nivelZona,
        BigDecimal factorTev,
        BigDecimal factorFhm,
        Instant updatedAt
) {}
