package com.sofka.cotizador.domain.exception;

/**
 * Excepción lanzada cuando se intenta calcular una cotización que no cumple
 * las precondiciones (estado incorrecto, sin ubicaciones, sin coberturas, etc.).
 */
public class CotizacionInvalidaException extends RuntimeException {
    
    public CotizacionInvalidaException(String message) {
        super(message);
    }
    
    public CotizacionInvalidaException(String message, Throwable cause) {
        super(message, cause);
    }
}
