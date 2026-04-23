package com.sofka.cotizador.infrastructure.exception;

/**
 * Excepcion lanzada cuando un servicio externo (core-ohs) no responde.
 * Mapeada a HTTP 503 por GlobalExceptionHandler.
 */
public class ServiceUnavailableException extends RuntimeException {

    private final String servicio;

    public ServiceUnavailableException(String servicio, Throwable cause) {
        super("Servicio no disponible: " + servicio, cause);
        this.servicio = servicio;
    }

    public String getServicio() {
        return servicio;
    }
}
