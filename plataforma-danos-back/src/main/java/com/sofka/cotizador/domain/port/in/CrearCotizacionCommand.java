package com.sofka.cotizador.domain.port.in;

/**
 * Comando de entrada para crear una nueva cotización.
 * SPEC-002 — Gestión de Folio de Cotización.
 */
public record CrearCotizacionCommand(
        String idempotencyKey,
        String usuarioUid
) {}
