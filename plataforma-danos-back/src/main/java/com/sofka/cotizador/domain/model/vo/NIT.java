package com.sofka.cotizador.domain.model.vo;

import java.util.Objects;

/**
 * Value Object que representa un NIT (Numero de Identificacion Tributaria).
 * Valida que contenga exactamente 9 digitos numericos.
 */
public record NIT(String value) {

    public NIT {
        Objects.requireNonNull(value, "NIT no puede ser nulo");
        if (!value.matches("\\d{9}")) {
            throw new IllegalArgumentException("NIT debe tener exactamente 9 digitos numericos");
        }
    }
}
