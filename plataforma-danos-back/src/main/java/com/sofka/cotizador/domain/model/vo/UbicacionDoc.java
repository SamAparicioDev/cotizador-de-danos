package com.sofka.cotizador.domain.model.vo;

import java.util.List;

/**
 * Value Object que representa una ubicación dentro del agregado Cotizacion.
 * Se almacena en columna JSONB ubicaciones de tabla cotizaciones.
 */
public record UbicacionDoc(
    String codigoPostal,
    String nivelZona,
    List<CoberturaDoc> coberturas
) {}
