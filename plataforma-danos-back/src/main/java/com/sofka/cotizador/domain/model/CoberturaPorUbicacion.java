package com.sofka.cotizador.domain.model;

import java.util.List;
import java.util.Objects;

public class CoberturaPorUbicacion {

    private final String ubicacionId;
    private List<Cobertura> coberturas;

    public CoberturaPorUbicacion(String ubicacionId, List<Cobertura> coberturas) {
        this.ubicacionId = Objects.requireNonNull(ubicacionId);
        this.coberturas = coberturas != null ? coberturas : List.of();
    }

    public boolean tieneIncendio() {
        return coberturas.stream().anyMatch(Cobertura::esIncendio);
    }

    public String getUbicacionId() { return ubicacionId; }
    public List<Cobertura> getCoberturas() { return coberturas; }
    public void setCoberturas(List<Cobertura> coberturas) { this.coberturas = coberturas; }
}
