package com.sofka.cotizador.domain.exception;

public class ZipCodeNotFoundException extends RuntimeException {
    private final String codigoPostal;

    public ZipCodeNotFoundException(String codigoPostal) {
        super("Codigo postal no encontrado: " + codigoPostal);
        this.codigoPostal = codigoPostal;
    }

    public String getCodigoPostal() { return codigoPostal; }
}
