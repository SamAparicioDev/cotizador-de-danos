package com.sofka.coreOhs.domain.agent.exception;

/**
 * Excepcion de dominio: se lanza cuando se intenta crear un agente
 * con un numero_identificacion ya registrado en el sistema.
 */
public class AgentYaExisteException extends RuntimeException {

    public AgentYaExisteException(String numeroIdentificacion) {
        super("Ya existe un agente con numero de identificacion: " + numeroIdentificacion);
    }
}
