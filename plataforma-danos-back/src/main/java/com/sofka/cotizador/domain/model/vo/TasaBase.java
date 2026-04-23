package com.sofka.cotizador.domain.model.vo;

import java.math.BigDecimal;

public record TasaBase(BigDecimal valor) {
    public TasaBase {
        if (valor != null && valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Tasa base debe ser >= 0");
        }
    }
}
