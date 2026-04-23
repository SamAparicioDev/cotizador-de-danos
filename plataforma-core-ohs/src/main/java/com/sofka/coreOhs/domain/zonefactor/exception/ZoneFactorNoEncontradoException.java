package com.sofka.coreOhs.domain.zonefactor.exception;

public class ZoneFactorNoEncontradoException extends RuntimeException {

    public ZoneFactorNoEncontradoException(String nivelZona) {
        super("No se encontro factor de zona para nivel: " + nivelZona);
    }
}
