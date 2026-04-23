package com.sofka.coreOhs.infrastructure.adapter.in.web.dto;

import com.sofka.coreOhs.domain.agent.model.vo.TipoIdentificacion;

import java.time.Instant;
import java.util.UUID;

public record AgentResponse(
        UUID id,
        String nombre,
        TipoIdentificacion tipoIdentificacion,
        String numeroIdentificacion,
        String email,
        String telefono,
        boolean activo,
        Instant createdAt,
        Instant updatedAt
) {}
