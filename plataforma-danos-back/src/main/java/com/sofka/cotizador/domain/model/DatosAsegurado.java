package com.sofka.cotizador.domain.model;

import com.sofka.cotizador.domain.model.vo.TipoIdentificacion;

import java.util.Objects;

/**
 * Value Object del agregado Cotizacion que encapsula los datos del asegurado.
 * Valida longitud de nombre (3-200) y domicilio (10-500).
 */
public record DatosAsegurado(
        String nombreAsegurado,
        TipoIdentificacion tipoIdentificacion,
        String numeroIdentificacion,
        String domicilio
) {

    public DatosAsegurado {
        Objects.requireNonNull(nombreAsegurado, "Nombre del asegurado no puede ser nulo");
        if (nombreAsegurado.length() < 3 || nombreAsegurado.length() > 200) {
            throw new IllegalArgumentException(
                    "Nombre del asegurado debe tener entre 3 y 200 caracteres");
        }
        Objects.requireNonNull(tipoIdentificacion, "Tipo de identificacion no puede ser nulo");
        Objects.requireNonNull(numeroIdentificacion, "Numero de identificacion no puede ser nulo");
        Objects.requireNonNull(domicilio, "Domicilio no puede ser nulo");
        if (domicilio.length() < 10 || domicilio.length() > 500) {
            throw new IllegalArgumentException(
                    "Domicilio debe tener entre 10 y 500 caracteres");
        }
    }
}
