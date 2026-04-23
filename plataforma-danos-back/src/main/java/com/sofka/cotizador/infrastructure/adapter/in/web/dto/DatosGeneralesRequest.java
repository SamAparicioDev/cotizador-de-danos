package com.sofka.cotizador.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO de entrada para el endpoint PATCH /api/v1/cotizaciones/{folio}/datos-generales.
 * La validacion de formato de identificacion y vigencia la hace el dominio.
 */
public record DatosGeneralesRequest(
        @NotBlank(message = "El nombre del asegurado es obligatorio")
        String nombreAsegurado,

        @NotBlank(message = "El tipo de identificacion es obligatorio")
        String tipoIdentificacion,

        @NotBlank(message = "El numero de identificacion es obligatorio")
        String numeroIdentificacion,

        @NotBlank(message = "El domicilio es obligatorio")
        String domicilio,

        @NotNull(message = "El agente es obligatorio")
        UUID agenteId,

        @NotNull(message = "La fecha de inicio de vigencia es obligatoria")
        LocalDate fechaInicio,

        @NotNull(message = "La fecha de fin de vigencia es obligatoria")
        LocalDate fechaFin,

        @NotNull(message = "La version es obligatoria para control de concurrencia")
        Integer version
) {}
