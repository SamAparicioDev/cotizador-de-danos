package com.sofka.cotizador.infrastructure.exception;

import java.util.UUID;

/**
 * Excepcion lanzada cuando el agente indicado no existe en el catalogo de core-ohs.
 * Mapeada a HTTP 400 por GlobalExceptionHandler.
 */
public class AgentNotFoundException extends RuntimeException {

    private final UUID agenteId;

    public AgentNotFoundException(UUID agenteId) {
        super("Agente no existe en catalogo: " + agenteId);
        this.agenteId = agenteId;
    }

    public UUID getAgenteId() {
        return agenteId;
    }
}
