package com.sofka.cotizador.domain.model;

import com.sofka.cotizador.domain.model.vo.EstadoUbicacion;
import com.sofka.cotizador.domain.model.vo.Giro;
import com.sofka.cotizador.domain.model.vo.Zona;
import java.time.Instant;
import java.util.Objects;

public class Ubicacion {

    private final String ubicacionId;
    private final String descripcionUbicacion;
    private final String codigoPostal;
    private final Zona zona;
    private final String colonia;
    private final String municipio;
    private final Giro giro;
    private final EstadoUbicacion estadoUbicacion;
    private final Instant fechaCreacion;
    private final Instant fechaActualizacion;

    public Ubicacion(String ubicacionId, String descripcionUbicacion, String codigoPostal,
                     Zona zona, String colonia, String municipio, Giro giro,
                     EstadoUbicacion estadoUbicacion, Instant fechaCreacion, Instant fechaActualizacion) {
        this.ubicacionId = Objects.requireNonNull(ubicacionId);
        this.descripcionUbicacion = validarDescripcion(descripcionUbicacion);
        this.codigoPostal = validarCodigoPostal(codigoPostal);
        this.zona = zona;
        this.colonia = colonia;
        this.municipio = municipio;
        this.giro = Objects.requireNonNull(giro, "Giro requerido");
        this.estadoUbicacion = Objects.requireNonNull(estadoUbicacion);
        this.fechaCreacion = Objects.requireNonNull(fechaCreacion);
        this.fechaActualizacion = Objects.requireNonNull(fechaActualizacion);
    }

    public boolean esCompleta() {
        return estadoUbicacion == EstadoUbicacion.COMPLETA
                && descripcionUbicacion != null && !descripcionUbicacion.isEmpty()
                && codigoPostal != null && zona != null && giro != null;
    }

    private String validarDescripcion(String desc) {
        if (desc == null || desc.isBlank() || desc.length() > 255)
            throw new IllegalArgumentException("Descripcion debe tener 1-255 caracteres");
        return desc;
    }

    private String validarCodigoPostal(String cp) {
        if (cp == null || !cp.matches("\\d{6}"))
            throw new IllegalArgumentException("Codigo postal debe tener exactamente 6 digitos");
        return cp;
    }

    public String getUbicacionId() { return ubicacionId; }
    public String getDescripcionUbicacion() { return descripcionUbicacion; }
    public String getCodigoPostal() { return codigoPostal; }
    public Zona getZona() { return zona; }
    public String getColonia() { return colonia; }
    public String getMunicipio() { return municipio; }
    public Giro getGiro() { return giro; }
    public EstadoUbicacion getEstadoUbicacion() { return estadoUbicacion; }
    public Instant getFechaCreacion() { return fechaCreacion; }
    public Instant getFechaActualizacion() { return fechaActualizacion; }
}
