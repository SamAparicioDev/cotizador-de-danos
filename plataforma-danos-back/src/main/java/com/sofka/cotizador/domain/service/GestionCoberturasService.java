package com.sofka.cotizador.domain.service;

import com.sofka.cotizador.domain.model.Cobertura;
import com.sofka.cotizador.domain.model.Cotizacion;
import com.sofka.cotizador.domain.model.vo.TasaBase;
import com.sofka.cotizador.domain.port.in.GestionCoberturasUseCase;
import com.sofka.cotizador.domain.port.out.CatalogoCoberturaPort;
import com.sofka.cotizador.domain.port.out.CotizacionRepositoryPort;
import com.sofka.cotizador.domain.port.out.FireTariffLookupPort;
import com.sofka.cotizador.infrastructure.exception.CotizacionNotFoundException;
import com.sofka.cotizador.infrastructure.exception.CotizacionVersionConflictException;
import com.sofka.cotizador.infrastructure.exception.FireTariffNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
public class GestionCoberturasService implements GestionCoberturasUseCase {

    private final CotizacionRepositoryPort cotizacionRepositoryPort;
    private final FireTariffLookupPort fireTariffLookupPort;
    private final CatalogoCoberturaPort catalogoCoberturaPort;

    @Override
    public Cotizacion guardarCoberturas(GuardarCoberturasCommand command) {
        Cotizacion cotizacion = cotizacionRepositoryPort.findByNumeroFolio(command.numeroFolio())
                .orElseThrow(() -> new CotizacionNotFoundException(command.numeroFolio()));

        if (!cotizacion.getVersion().equals(command.version())) {
            throw new CotizacionVersionConflictException(
                    command.numeroFolio(), cotizacion.getVersion(), command.version());
        }

        List<Cobertura> coberturas = enrichWithTasaIncendio(command.coberturas());

        boolean tieneIncendio = coberturas.stream().anyMatch(Cobertura::esIncendio);
        if (!tieneIncendio) {
            throw new IllegalArgumentException(
                    "Cada ubicacion debe tener al menos la cobertura de Incendio");
        }

        coberturas.forEach(Cobertura::validar);

        cotizacion.guardarCoberturas(command.ubicacionId(), coberturas, command.usuario());
        cotizacion.transicionarAEnProceso();

        return cotizacionRepositoryPort.save(cotizacion);
    }

    private List<Cobertura> enrichWithTasaIncendio(List<Cobertura> coberturas) {
        List<Cobertura> result = new ArrayList<>();
        for (Cobertura c : coberturas) {
            if (c.esIncendio() && (c.getTasaBase() == null || c.getTasaBase().valor() == null)) {
                BigDecimal tasa = fetchTasaIncendio(c.getCoberturaId());
                result.add(new Cobertura(c.getCoberturaId(), c.getNombre(),
                        c.getSumaAsegurada(), c.getDeducible(),
                        tasa != null ? new TasaBase(tasa) : null,
                        c.getGarantias()));
            } else {
                result.add(c);
            }
        }
        return result;
    }

    private BigDecimal fetchTasaIncendio(String claveIncendio) {
        try {
            return fireTariffLookupPort.obtenerTasaIncendio(claveIncendio);
        } catch (FireTariffNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.warn("Timeout o error consultando tasa incendio para {}: {}", claveIncendio, e.getMessage());
            return null;
        }
    }
}
