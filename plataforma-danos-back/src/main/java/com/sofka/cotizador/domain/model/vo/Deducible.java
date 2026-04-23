package com.sofka.cotizador.domain.model.vo;

import java.math.BigDecimal;
import java.util.Objects;

public record Deducible(String tipo, BigDecimal valor) {
    public Deducible {
        Objects.requireNonNull(tipo, "Tipo de deducible no puede ser null");
        Objects.requireNonNull(valor, "Valor de deducible no puede ser null");
        validar(tipo, valor);
    }

    private static void validar(String tipo, BigDecimal valor) {
        if ("porcentaje".equals(tipo)) {
            if (valor.compareTo(BigDecimal.ZERO) < 0 || valor.compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException("Deducible porcentual no puede exceder 100%");
            }
        } else if ("monto".equals(tipo)) {
            if (valor.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Deducible en monto debe ser mayor a $0");
            }
        } else {
            throw new IllegalArgumentException(
                    "Tipo de deducible invalido: " + tipo + ". Use 'porcentaje' o 'monto'");
        }
    }
}
