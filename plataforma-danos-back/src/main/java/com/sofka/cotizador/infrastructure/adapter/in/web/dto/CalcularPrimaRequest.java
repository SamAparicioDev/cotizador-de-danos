package com.sofka.cotizador.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Request DTO para calcular prima neta y comercial.
 * Requiere version para optimistic locking.
 */
public record CalcularPrimaRequest(
    @NotNull(message = "version es requerida para optimistic locking")
    Integer version
) {}
