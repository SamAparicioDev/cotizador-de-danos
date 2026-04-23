package com.sofka.cotizador.domain.port.out;

import com.sofka.cotizador.domain.model.vo.ZoneFactor;

/**
 * Puerto de salida (output port) para obtener factores de zona desde plataforma-core-ohs.
 * Implementado por CoreOhsZoneFactorAdapter en infrastructure.
 */
public interface ZoneFactorLookupPort {
    
    /**
     * Obtiene los factores TEV y FHM para un nivel de zona específico.
     *
     * @param nivelZona código de zona (ej: "ZONA_1")
     * @return ZoneFactor con factorTEV y factorFHM
     * @throws com.sofka.cotizador.domain.exception.ZoneFactorNoEncontradoException si no existe
     */
    ZoneFactor obtenerFactores(String nivelZona);
}
