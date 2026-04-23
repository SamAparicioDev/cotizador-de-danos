package com.sofka.cotizador.domain.port.in;

import com.sofka.cotizador.domain.model.Cotizacion;

/**
 * Puerto de entrada (input port) para crear una nueva cotización.
 * Retorna un resultado que indica si la cotización fue creada o era idempotente.
 * SPEC-002 — Gestión de Folio de Cotización.
 */
public interface CrearCotizacionUseCase {

    /**
     * Resultado de la creación de cotización.
     *
     * @param cotizacion la cotización creada o recuperada
     * @param esNueva    true si se creó en este request, false si era idempotente
     */
    record CrearCotizacionResult(Cotizacion cotizacion, boolean esNueva) {}

    /**
     * Crea una cotización nueva o retorna la existente si la idempotency key ya fue usada.
     *
     * @param command datos de creación con idempotency key y UID del usuario
     * @return resultado con la cotización y bandera de novedad
     */
    CrearCotizacionResult crear(CrearCotizacionCommand command);
}
