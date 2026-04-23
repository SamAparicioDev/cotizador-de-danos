package com.sofka.cotizador.infrastructure.adapter.in.web.dto;

import com.sofka.cotizador.domain.model.Ubicacion;
import java.time.Instant;

public record UbicacionResponse(
        String ubicacionId,
        String descripcionUbicacion,
        String codigoPostal,
        ZonaDto zona,
        String colonia,
        String municipio,
        GiroDto giro,
        String estadoUbicacion,
        Instant fechaCreacion,
        Instant fechaActualizacion
) {
    public record ZonaDto(String tipo, String nivel) {}
    public record GiroDto(String nombre, String claveIncendio) {}

    public static UbicacionResponse fromDomain(Ubicacion u) {
        ZonaDto zona = u.getZona() != null
                ? new ZonaDto(u.getZona().tipo(), u.getZona().nivel())
                : null;
        GiroDto giro = u.getGiro() != null
                ? new GiroDto(u.getGiro().nombre(), u.getGiro().claveIncendio())
                : null;
        return new UbicacionResponse(
                u.getUbicacionId(),
                u.getDescripcionUbicacion(),
                u.getCodigoPostal(),
                zona,
                u.getColonia(),
                u.getMunicipio(),
                giro,
                u.getEstadoUbicacion().name(),
                u.getFechaCreacion(),
                u.getFechaActualizacion()
        );
    }
}
