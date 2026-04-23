package com.sofka.cotizador.domain.exception;

public class UltimaUbicacionException extends RuntimeException {
    public UltimaUbicacionException() {
        super("No se puede eliminar la ultima ubicacion en cotizaciones en proceso");
    }
}
