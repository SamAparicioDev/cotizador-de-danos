package com.sofka.cotizador.domain.port.out;

/**
 * Puerto de salida para integración con plataforma-core-ohs.
 * El dominio define el contrato; la infraestructura HTTP lo implementa.
 * SPEC-002 — Gestión de Folio de Cotización.
 */
public interface CoreOhsPort {

    /**
     * Genera un nuevo folio único llamando al endpoint POST /v1/folios de core-ohs.
     *
     * @return número de folio en formato "COT-000001"
     * @throws com.sofka.cotizador.infrastructure.exception.ServiceUnavailableException si core-ohs no responde
     */
    String generarFolio();
}
