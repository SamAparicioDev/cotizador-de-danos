package com.sofka.cotizador.domain.model;

import com.sofka.cotizador.domain.model.vo.Deducible;
import com.sofka.cotizador.domain.model.vo.SumaAsegurada;
import com.sofka.cotizador.domain.model.vo.TasaBase;

import java.util.List;
import java.util.Objects;

public class Cobertura {

    private final String coberturaId;
    private final String nombre;
    private final SumaAsegurada sumaAsegurada;
    private final Deducible deducible;
    private final TasaBase tasaBase;
    private final List<String> garantias;

    public Cobertura(String coberturaId, String nombre, SumaAsegurada sumaAsegurada,
                     Deducible deducible, TasaBase tasaBase, List<String> garantias) {
        this.coberturaId = Objects.requireNonNull(coberturaId, "coberturaId requerido");
        this.nombre = Objects.requireNonNull(nombre, "nombre requerido");
        this.sumaAsegurada = Objects.requireNonNull(sumaAsegurada, "sumaAsegurada requerida");
        this.deducible = Objects.requireNonNull(deducible, "deducible requerido");
        this.tasaBase = tasaBase;
        this.garantias = garantias != null ? List.copyOf(garantias) : List.of();
    }

    public boolean esIncendio() {
        return "cob-incendio".equals(coberturaId);
    }

    public void validar() {
        if (esIncendio() && (tasaBase == null || tasaBase.valor() == null)) {
            throw new IllegalArgumentException("Cobertura Incendio requiere tasa base valida");
        }
    }

    public String getCoberturaId() { return coberturaId; }
    public String getNombre() { return nombre; }
    public SumaAsegurada getSumaAsegurada() { return sumaAsegurada; }
    public Deducible getDeducible() { return deducible; }
    public TasaBase getTasaBase() { return tasaBase; }
    public List<String> getGarantias() { return garantias; }
}
