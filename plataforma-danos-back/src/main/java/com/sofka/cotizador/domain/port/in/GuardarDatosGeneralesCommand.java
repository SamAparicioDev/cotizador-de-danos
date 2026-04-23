package com.sofka.cotizador.domain.port.in;

import com.sofka.cotizador.domain.model.vo.TipoIdentificacion;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Comando de entrada para el caso de uso GuardarDatosGenerales.
 * Transporta los datos crudos desde el adaptador web hacia el dominio.
 */
public record GuardarDatosGeneralesCommand(
        String numeroFolio,
        String nombreAsegurado,
        TipoIdentificacion tipoIdentificacion,
        String numeroIdentificacion,
        String domicilio,
        UUID agenteId,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        Integer version,
        String usuarioUid
) {}
