package com.sofka.cotizador.infrastructure.adapter.out.persistence.entity;

/**
 * Estructura JSONB para la columna datos_asegurado en la tabla cotizaciones.
 * Se serializa/deserializa con Jackson via @JdbcTypeCode(SqlTypes.JSON).
 */
public record DatosAseguradoDoc(
        String nombreAsegurado,
        String tipoIdentificacion,
        String numeroIdentificacion,
        String domicilio
) {}
