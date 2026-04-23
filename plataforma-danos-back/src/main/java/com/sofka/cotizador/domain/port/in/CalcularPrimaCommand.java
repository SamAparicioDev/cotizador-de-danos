package com.sofka.cotizador.domain.port.in;

/**
 * Comando para calcular la prima neta y comercial de una cotización.
 * Requiere version para optimistic locking.
 */
public record CalcularPrimaCommand(
    String numeroFolio,
    Integer version
) {}
