package com.sofka.cotizador.infrastructure.exception;

/**
 * Excepcion lanzada cuando no se encuentra una cotizacion por su numero de folio.
 * Mapeada a HTTP 404 por GlobalExceptionHandler.
 */
public class CotizacionNotFoundException extends RuntimeException {

    private final String numeroFolio;

    public CotizacionNotFoundException(String numeroFolio) {
        super("Cotizacion no encontrada: " + numeroFolio);
        this.numeroFolio = numeroFolio;
    }

    public String getNumeroFolio() {
        return numeroFolio;
    }
}
