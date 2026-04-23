package com.sofka.cotizador.infrastructure.adapter.in.web.dto;

import com.sofka.cotizador.domain.model.Cobertura;
import com.sofka.cotizador.domain.model.CoberturaPorUbicacion;
import com.sofka.cotizador.domain.model.Cotizacion;

import java.time.Instant;
import java.util.List;

public record CotizacionResponse(
        String numeroFolio,
        String estadoCotizacion,
        Integer version,
        String usuarioModifico,
        List<UbicacionResponse> ubicaciones,
        List<CoberturaPorUbicacionResponse> coberturasPorlubicacion,
        Instant createdAt,
        Instant updatedAt
) {

    public static CotizacionResponse fromDomain(Cotizacion cotizacion) {
        List<UbicacionResponse> ubicaciones = cotizacion.getUbicaciones() == null
                ? List.of()
                : cotizacion.getUbicaciones().stream().map(UbicacionResponse::fromDomain).toList();

        List<CoberturaPorUbicacionResponse> coberturas = cotizacion.getCoberturasPorlubicacion() == null
                ? List.of()
                : cotizacion.getCoberturasPorlubicacion().stream()
                        .map(CotizacionResponse::toCoberturaPorUbicacionResponse)
                        .toList();

        return new CotizacionResponse(
                cotizacion.getNumeroFolio(),
                cotizacion.getEstadoCotizacion(),
                cotizacion.getVersion(),
                cotizacion.getUsuarioModifico(),
                ubicaciones,
                coberturas,
                cotizacion.getCreatedAt(),
                cotizacion.getUpdatedAt()
        );
    }

    private static CoberturaPorUbicacionResponse toCoberturaPorUbicacionResponse(CoberturaPorUbicacion cpu) {
        List<CoberturaPorUbicacionResponse.CoberturaItemResponse> items = cpu.getCoberturas() == null
                ? List.of()
                : cpu.getCoberturas().stream().map(CotizacionResponse::toCoberturaItemResponse).toList();
        return new CoberturaPorUbicacionResponse(cpu.getUbicacionId(), items);
    }

    private static CoberturaPorUbicacionResponse.CoberturaItemResponse toCoberturaItemResponse(Cobertura c) {
        CoberturaPorUbicacionResponse.DeducibleResponse deducible = c.getDeducible() != null
                ? new CoberturaPorUbicacionResponse.DeducibleResponse(
                        c.getDeducible().tipo(), c.getDeducible().valor())
                : null;
        return new CoberturaPorUbicacionResponse.CoberturaItemResponse(
                c.getCoberturaId(),
                c.getNombre(),
                c.getSumaAsegurada().valor(),
                deducible,
                c.getTasaBase() != null ? c.getTasaBase().valor() : null,
                c.getGarantias()
        );
    }
}
