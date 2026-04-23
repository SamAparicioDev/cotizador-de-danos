package com.sofka.coreOhs.domain.zipcode.model;

import com.sofka.coreOhs.domain.zipcode.model.vo.CodigoPostal;

import java.time.Instant;

/**
 * Aggregate root del dominio ZipCode.
 * Representa un codigo postal mapeado a zona geografica.
 * codigoPostal es la clave primaria (PK).
 */
public class ZipCode {

    private final CodigoPostal codigoPostal;
    private String nivelZona;
    private String colonia;
    private String municipio;
    private String estadoGeo;
    private Instant updatedAt;

    private ZipCode(CodigoPostal codigoPostal, String nivelZona,
                    String colonia, String municipio, String estadoGeo, Instant updatedAt) {
        this.codigoPostal = codigoPostal;
        this.nivelZona = nivelZona;
        this.colonia = colonia;
        this.municipio = municipio;
        this.estadoGeo = estadoGeo;
        this.updatedAt = updatedAt;
    }

    /**
     * Factory method para crear un nuevo ZipCode con estado valido.
     */
    public static ZipCode crear(String codigoPostal, String nivelZona,
                                String colonia, String municipio, String estadoGeo) {
        return new ZipCode(
                new CodigoPostal(codigoPostal),
                nivelZona, colonia, municipio, estadoGeo,
                Instant.now()
        );
    }

    /**
     * Reconstruye un ZipCode desde persistencia.
     */
    public static ZipCode reconstituir(String codigoPostal, String nivelZona,
                                       String colonia, String municipio,
                                       String estadoGeo, Instant updatedAt) {
        return new ZipCode(new CodigoPostal(codigoPostal),
                nivelZona, colonia, municipio, estadoGeo, updatedAt);
    }

    /**
     * Actualiza los campos modificables del codigo postal.
     */
    public void actualizar(String nivelZona, String colonia, String municipio, String estadoGeo) {
        this.nivelZona = nivelZona;
        this.colonia = colonia;
        this.municipio = municipio;
        this.estadoGeo = estadoGeo;
        this.updatedAt = Instant.now();
    }

    public String getCodigoPostal() { return codigoPostal.value(); }
    public String getNivelZona() { return nivelZona; }
    public String getColonia() { return colonia; }
    public String getMunicipio() { return municipio; }
    public String getEstadoGeo() { return estadoGeo; }
    public Instant getUpdatedAt() { return updatedAt; }
}
