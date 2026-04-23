package com.sofka.cotizador.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * DTO de entrada para el endpoint POST /api/v1/auth/login.
 */
public record LoginRequest(
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email debe tener formato valido")
        String email,

        @NotBlank(message = "La contrasena es obligatoria")
        String password
) {}
