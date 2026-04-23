package com.sofka.coreOhs.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;

public record ActualizarZipCodeRequest(
        @NotBlank(message = "El nivel de zona es obligatorio")
        String nivelZona,

        String colonia,
        String municipio,
        String estadoGeo
) {}
