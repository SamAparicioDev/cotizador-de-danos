package com.sofka.coreOhs.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CrearZipCodeRequest(
        @NotBlank(message = "El codigo postal es obligatorio")
        @Pattern(regexp = "\\d{6}", message = "Codigo postal debe tener 6 digitos numericos")
        String codigoPostal,

        @NotBlank(message = "El nivel de zona es obligatorio")
        String nivelZona,

        String colonia,
        String municipio,
        String estadoGeo
) {}
