package com.sofka.coreOhs.domain.zipcode.model.vo;

/**
 * Value Object: codigo postal colombiano.
 * Invariante: exactamente 6 digitos numericos.
 */
public record CodigoPostal(String value) {

    public CodigoPostal {
        if (value == null || !value.matches("\\d{6}")) {
            throw new IllegalArgumentException(
                    "Codigo postal debe tener exactamente 6 digitos numericos");
        }
    }
}
