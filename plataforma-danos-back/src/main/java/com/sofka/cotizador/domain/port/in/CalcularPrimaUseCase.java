package com.sofka.cotizador.domain.port.in;

import com.sofka.cotizador.domain.model.vo.FinanzasDoc;

/**
 * Puerto de entrada (input port) para el caso de uso de cálculo de prima.
 * Implementado por CalculoPrimaService en el dominio.
 */
public interface CalcularPrimaUseCase {
    
    /**
     * Calcula la prima neta y comercial de una cotización.
     * Transición atómica de EN_PROCESO → CALCULADA.
     *
     * @param command datos del comando (folio, version)
     * @return FinanzasDoc con el desglose completo
     * @throws com.sofka.cotizador.domain.exception.CotizacionInvalidaException si no cumple precondiciones
     * @throws com.sofka.cotizador.infrastructure.exception.CotizacionVersionConflictException si version no coincide
     * @throws com.sofka.cotizador.domain.exception.ZoneFactorNoEncontradoException si una zona no existe
     */
    FinanzasDoc calcular(CalcularPrimaCommand command);
}
