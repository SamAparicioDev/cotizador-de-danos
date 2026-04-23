package com.sofka.cotizador.infrastructure.adapter.out.persistence.entity;

import java.math.BigDecimal;
import java.util.List;

public class CoberturaDoc {
    public String coberturaId;
    public String nombre;
    public BigDecimal sumaAsegurada;
    public DeducibleDoc deducible;
    public BigDecimal tasaBase;
    public List<String> garantias;
}
