package com.sofka.cotizador.domain.model.vo;

import java.math.BigDecimal;
import java.util.Objects;

public record SumaAsegurada(BigDecimal valor) {
    public SumaAsegurada {
        Objects.requireNonNull(valor, "SumaAsegurada no puede ser null");
        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Suma asegurada debe ser mayor a $0");
        }
    }
}
