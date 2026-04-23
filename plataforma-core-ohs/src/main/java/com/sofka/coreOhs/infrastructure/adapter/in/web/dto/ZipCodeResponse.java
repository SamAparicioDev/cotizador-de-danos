package com.sofka.coreOhs.infrastructure.adapter.in.web.dto;

import java.time.Instant;

public record ZipCodeResponse(
        String codigoPostal,
        String nivelZona,
        String colonia,
        String municipio,
        String estadoGeo,
        Instant updatedAt
) {}
