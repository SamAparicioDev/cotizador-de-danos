package com.sofka.cotizador.domain.exception;

/**
 * Excepción lanzada cuando no se encuentra un factor de zona en plataforma-core-ohs.
 */
public class ZoneFactorNoEncontradoException extends RuntimeException {
    
    public ZoneFactorNoEncontradoException(String message) {
        super(message);
    }
    
    public ZoneFactorNoEncontradoException(String message, Throwable cause) {
        super(message, cause);
    }
}
