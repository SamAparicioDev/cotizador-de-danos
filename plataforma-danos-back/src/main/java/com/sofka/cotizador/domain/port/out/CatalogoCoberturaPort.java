package com.sofka.cotizador.domain.port.out;

import java.util.List;

public interface CatalogoCoberturaPort {
    List<CoberturaDefinicion> obtenerCatalogo();

    record CoberturaDefinicion(
            String coberturaId,
            String nombre,
            boolean obligatoria,
            List<GarantiaDefinicion> garantias) {}

    record GarantiaDefinicion(String garantiaId, String nombre) {}
}
