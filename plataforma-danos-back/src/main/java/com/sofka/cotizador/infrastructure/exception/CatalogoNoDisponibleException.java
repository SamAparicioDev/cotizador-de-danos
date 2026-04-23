package com.sofka.cotizador.infrastructure.exception;

public class CatalogoNoDisponibleException extends RuntimeException {

    public CatalogoNoDisponibleException(String message) {
        super(message);
    }

    public CatalogoNoDisponibleException(String message, Throwable cause) {
        super(message, cause);
    }
}
