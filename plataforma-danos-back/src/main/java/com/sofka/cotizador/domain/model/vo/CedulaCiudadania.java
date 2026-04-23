package com.sofka.cotizador.domain.model.vo;

import java.util.Objects;

/**
 * Value Object que representa una Cedula de Ciudadania colombiana.
 * Valida que contenga entre 8 y 10 digitos numericos.
 */
public record CedulaCiudadania(String value) {

    public CedulaCiudadania {
        Objects.requireNonNull(value, "Cedula no puede ser nula");
        if (!value.matches("\\d{8,10}")) {
            throw new IllegalArgumentException("Cedula debe tener entre 8 y 10 digitos numericos");
        }
    }
}
