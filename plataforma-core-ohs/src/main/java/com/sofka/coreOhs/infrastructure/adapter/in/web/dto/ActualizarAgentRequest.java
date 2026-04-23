package com.sofka.coreOhs.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ActualizarAgentRequest(
        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        @Email(message = "El email no tiene formato valido")
        @NotBlank(message = "El email es obligatorio")
        String email,

        String telefono,

        @NotNull(message = "El campo activo es obligatorio")
        Boolean activo
) {}
