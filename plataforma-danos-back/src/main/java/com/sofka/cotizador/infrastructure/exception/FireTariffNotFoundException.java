package com.sofka.cotizador.infrastructure.exception;

public class FireTariffNotFoundException extends RuntimeException {

    private final String claveIncendio;

    public FireTariffNotFoundException(String claveIncendio) {
        super("Clave de incendio no valida para este giro: " + claveIncendio);
        this.claveIncendio = claveIncendio;
    }

    public String getClaveIncendio() { return claveIncendio; }
}
