package com.sofka.cotizador.infrastructure.adapter.out.persistence.entity;

import java.time.LocalDate;

/**
 * Estructura JSONB para exponer datos de vigencia en la respuesta HTTP.
 * Calculada en el mapper a partir de vigenciaInicio y vigenciaFin de CotizacionEntity.
 */
public record VigenciaDoc(
        LocalDate fechaInicio,
        LocalDate fechaFin,
        int diasCobertura
) {}
