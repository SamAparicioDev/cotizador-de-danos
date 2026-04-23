package com.sofka.cotizador.domain.exception;

public class UbicacionNotFoundException extends RuntimeException {
    public UbicacionNotFoundException(String ubicacionId) {
        super("Ubicacion no encontrada: " + ubicacionId);
    }
}
