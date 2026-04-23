package com.sofka.cotizador.domain.port.in;

import com.sofka.cotizador.domain.model.Cotizacion;

/**
 * Puerto de entrada (input port) para guardar los datos generales del asegurado.
 * Define el contrato del caso de uso sin exponer detalles de implementacion.
 */
public interface GuardarDatosGeneralesUseCase {

    /**
     * Ejecuta las validaciones de dominio y persiste los datos generales del asegurado.
     *
     * @param command datos de entrada validados por el adaptador web
     * @return cotizacion actualizada con datos generales y transicion de estado
     */
    Cotizacion ejecutar(GuardarDatosGeneralesCommand command);
}
