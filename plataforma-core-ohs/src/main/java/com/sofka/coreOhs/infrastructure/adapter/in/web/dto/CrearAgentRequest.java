package com.sofka.coreOhs.infrastructure.adapter.in.web.dto;

import com.sofka.coreOhs.domain.agent.model.vo.TipoIdentificacion;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CrearAgentRequest(
        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        @NotNull(message = "El tipo de identificacion es obligatorio")
        TipoIdentificacion tipoIdentificacion,

        @NotBlank(message = "El numero de identificacion es obligatorio")
        String numeroIdentificacion,

        @Email(message = "El email no tiene formato valido")
        @NotBlank(message = "El email es obligatorio")
        String email,

        String telefono
) {}
