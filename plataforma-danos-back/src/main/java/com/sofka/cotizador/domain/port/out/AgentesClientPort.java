package com.sofka.cotizador.domain.port.out;

import java.util.UUID;

/**
 * Puerto de salida para validar la existencia de agentes en plataforma-core-ohs.
 * El dominio no conoce la implementacion HTTP — solo el contrato.
 */
public interface AgentesClientPort {

    /**
     * Verifica si un agente existe en el catalogo de core-ohs.
     *
     * @param agenteId identificador del agente
     * @return true si el agente existe y esta activo
     */
    boolean existeAgente(UUID agenteId);
}
