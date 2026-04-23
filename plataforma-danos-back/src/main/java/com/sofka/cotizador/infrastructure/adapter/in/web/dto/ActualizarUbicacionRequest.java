package com.sofka.cotizador.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ActualizarUbicacionRequest(
        @NotBlank @Size(max = 255) String descripcionUbicacion,
        @NotBlank @Pattern(regexp = "\\d{6}", message = "Codigo postal debe tener 6 digitos") String codigoPostal,
        @NotBlank String giroClave,
        @NotBlank String giroNombre,
        @NotNull Integer version
) {}
