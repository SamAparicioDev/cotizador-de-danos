package com.sofka.coreOhs.domain.agent.exception;

import java.util.UUID;

/**
 * Excepcion de dominio: se lanza cuando no se encuentra un agente por su ID.
 */
public class AgentNoEncontradoException extends RuntimeException {

    public AgentNoEncontradoException(UUID id) {
        super("No se encontro agente con id: " + id);
    }
}
