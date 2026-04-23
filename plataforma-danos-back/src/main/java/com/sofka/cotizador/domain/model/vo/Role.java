package com.sofka.cotizador.domain.model.vo;

/**
 * Roles validos del sistema. Solo existen dos roles segun la regla de negocio RN-01.
 */
public enum Role {

    /** Puede crear cotizaciones, capturar datos y consultar catalogos (solo lectura). */
    EJECUTIVO_CUENTA,

    /** Puede gestionar catalogos maestros en plataforma-core-ohs. */
    ADMINISTRADOR
}
