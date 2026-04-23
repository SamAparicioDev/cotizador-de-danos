package com.sofka.coreOhs.domain.agent.model.vo;

public enum TipoIdentificacion {
    CC("Cédula de Ciudadanía"),
    CE("Cédula de Extranjería"),
    NIT("NIT"),
    PASAPORTE("Pasaporte");

    private final String descripcion;

    TipoIdentificacion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
