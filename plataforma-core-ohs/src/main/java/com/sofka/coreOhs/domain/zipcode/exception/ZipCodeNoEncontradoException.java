package com.sofka.coreOhs.domain.zipcode.exception;

public class ZipCodeNoEncontradoException extends RuntimeException {

    public ZipCodeNoEncontradoException(String codigoPostal) {
        super("No se encontro codigo postal: " + codigoPostal);
    }
}
