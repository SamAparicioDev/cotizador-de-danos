package com.sofka.cotizador.infrastructure.adapter.out.persistence.entity;

import java.time.Instant;

public class UbicacionDoc {
    public String ubicacionId;
    public String descripcionUbicacion;
    public String codigoPostal;
    public ZonaDoc zona;
    public String colonia;
    public String municipio;
    public GiroDoc giro;
    public String estadoUbicacion;
    public Instant fechaCreacion;
    public Instant fechaActualizacion;

    public static class ZonaDoc {
        public String tipo;
        public String nivel;
    }

    public static class GiroDoc {
        public String nombre;
        public String claveIncendio;
    }
}
