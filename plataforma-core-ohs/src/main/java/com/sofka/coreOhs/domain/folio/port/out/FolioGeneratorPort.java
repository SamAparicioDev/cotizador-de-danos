package com.sofka.coreOhs.domain.folio.port.out;

/**
 * Puerto de salida: genera un nuevo folio único para una cotización.
 * El folio tiene formato COT-XXXXXX (6 dígitos con padding de ceros).
 * SPEC-002 — Gestión de Folio de Cotización.
 */
public interface FolioGeneratorPort {

    /**
     * Genera un nuevo folio incrementando la secuencia atómica de base de datos.
     *
     * @return folio con formato "COT-000001"
     */
    String generarNuevoFolio();
}
