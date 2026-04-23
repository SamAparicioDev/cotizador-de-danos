package com.sofka.coreOhs.domain.firetariff.exception;

public class FireTariffNoEncontradaException extends RuntimeException {

    public FireTariffNoEncontradaException(String claveIncendio) {
        super("No se encontro tarifa de incendio con clave: " + claveIncendio);
    }
}
