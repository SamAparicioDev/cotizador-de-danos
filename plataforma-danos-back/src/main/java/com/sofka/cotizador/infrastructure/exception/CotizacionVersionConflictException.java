package com.sofka.cotizador.infrastructure.exception;

/**
 * Excepcion de conflicto de version optimista para cotizaciones.
 * Lanzada cuando la version del comando no coincide con la version persistida.
 * Mapeada a HTTP 409 por GlobalExceptionHandler.
 */
public class CotizacionVersionConflictException extends RuntimeException {

    private final String numeroFolio;
    private final int versionActual;
    private final int versionRecibida;

    public CotizacionVersionConflictException(String numeroFolio, int versionActual, int versionRecibida) {
        super(String.format(
                "Conflicto de version en cotizacion %s: version actual=%d, version recibida=%d",
                numeroFolio, versionActual, versionRecibida));
        this.numeroFolio = numeroFolio;
        this.versionActual = versionActual;
        this.versionRecibida = versionRecibida;
    }

    public String getNumeroFolio() { return numeroFolio; }
    public int getVersionActual() { return versionActual; }
    public int getVersionRecibida() { return versionRecibida; }
}
