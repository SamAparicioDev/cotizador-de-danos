package com.sofka.cotizador.infrastructure.adapter.in.web.dto;

import com.sofka.cotizador.infrastructure.adapter.out.persistence.entity.DatosAseguradoDoc;
import com.sofka.cotizador.infrastructure.adapter.out.persistence.entity.VigenciaDoc;

import java.time.Instant;

/**
 * DTO de respuesta para el endpoint PATCH /api/v1/cotizaciones/{folio}/datos-generales.
 * Inmutable — nunca expone entidades JPA directamente.
 */
public record DatosGeneralesResponse(
        String numeroFolio,
        String estadoCotizacion,
        Integer version,
        DatosAseguradoDoc datosAsegurado,
        String agenteId,
        VigenciaDoc vigencia,
        String usuarioModifico,
        Instant fechaCreacion,
        Instant fechaUltimaActualizacion
) {}
