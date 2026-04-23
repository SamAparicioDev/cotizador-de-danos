package com.sofka.cotizador.domain.port.in;

import com.sofka.cotizador.domain.model.Cobertura;
import com.sofka.cotizador.domain.model.Cotizacion;

import java.util.List;

public interface GestionCoberturasUseCase {
    Cotizacion guardarCoberturas(GuardarCoberturasCommand command);

    record GuardarCoberturasCommand(
            String numeroFolio,
            String ubicacionId,
            List<Cobertura> coberturas,
            Integer version,
            String usuario
    ) {}
}
