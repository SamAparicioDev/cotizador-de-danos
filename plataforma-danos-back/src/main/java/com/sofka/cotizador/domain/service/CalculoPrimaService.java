package com.sofka.cotizador.domain.service;

import com.sofka.cotizador.domain.exception.CotizacionInvalidaException;
import com.sofka.cotizador.domain.exception.ZoneFactorNoEncontradoException;
import com.sofka.cotizador.domain.model.vo.*;
import com.sofka.cotizador.domain.port.in.CalcularPrimaCommand;
import com.sofka.cotizador.domain.port.in.CalcularPrimaUseCase;
import com.sofka.cotizador.domain.port.out.CotizacionRepositoryPort;
import com.sofka.cotizador.domain.port.out.ZoneFactorLookupPort;
import com.sofka.cotizador.infrastructure.exception.CotizacionNotFoundException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Servicio de dominio que implementa el caso de uso de cálculo de prima.
 * POJO puro — sin anotaciones de Spring (se registra en DomainConfig).
 * Contiene la lógica de negocio del cálculo según SPEC-006.
 */
public class CalculoPrimaService implements CalcularPrimaUseCase {

    private final CotizacionRepositoryPort cotizacionRepo;
    private final ZoneFactorLookupPort zoneFactorPort;
    private final BigDecimal recargoComercial;

    public CalculoPrimaService(
            CotizacionRepositoryPort cotizacionRepo,
            ZoneFactorLookupPort zoneFactorPort,
            BigDecimal recargoComercial) {
        this.cotizacionRepo = cotizacionRepo;
        this.zoneFactorPort = zoneFactorPort;
        this.recargoComercial = recargoComercial;
    }

    @Override
    public FinanzasDoc calcular(CalcularPrimaCommand command) {
        // 1. Obtener cotización
        var cotizacion = cotizacionRepo.findByNumeroFolio(command.numeroFolio())
            .orElseThrow(() -> new CotizacionNotFoundException(
                "Cotización no encontrada: " + command.numeroFolio()));

        // 2. Validar versión (optimistic locking)
        if (!cotizacion.getVersion().equals(command.version())) {
            throw new CotizacionInvalidaException(
                "Versión desactualizada. Se esperaba " + cotizacion.getVersion() +
                " pero se recibió " + command.version());
        }

        // 3. Validar estado y contenido pre-cálculo
        cotizacion.validarParaCalculo();

        // 4. Deduplicar nivel_zonas de todas las ubicaciones
        Set<String> nivelesZonaUnicos = cotizacion.getUbicaciones().stream()
            .map(ubicacion -> ubicacion.getZona().nivel())
            .collect(Collectors.toSet());

        // 5. Buscar factores (deduplicados, en caché local)
        Map<String, ZoneFactor> zoneFactorCache = new HashMap<>();
        for (String nivel : nivelesZonaUnicos) {
            try {
                zoneFactorCache.put(nivel, zoneFactorPort.obtenerFactores(nivel));
            } catch (ZoneFactorNoEncontradoException e) {
                throw new CotizacionInvalidaException(
                    "Factor de zona no encontrado: " + nivel, e);
            }
        }

        // 6. Calcular prima por ubicación
        List<DesgloseUbicacionDoc> desglose = new ArrayList<>();
        BigDecimal primaNetaTotal = BigDecimal.ZERO;

        for (var ubicacion : cotizacion.getUbicaciones()) {
            var coberturasUbicacion = cotizacion.getCoberturasPorlubicacion().stream()
                    .filter(cpu -> cpu.getUbicacionId().equals(ubicacion.getUbicacionId()))
                    .findFirst()
                    .orElseThrow(() -> new CotizacionInvalidaException(
                            "Ubicación sin coberturas: " + ubicacion.getUbicacionId()));

            ZoneFactor factors = zoneFactorCache.get(ubicacion.getZona().nivel());

            // Suma de coberturas × factores
            BigDecimal sumaCoberturas = coberturasUbicacion.getCoberturas().stream()
                .map(cob -> cob.getTasaBase().valor().multiply(cob.getSumaAsegurada().valor()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal primaNetaUbicacion = sumaCoberturas
                .multiply(factors.factorTEV())
                .multiply(factors.factorFHM());

            primaNetaTotal = primaNetaTotal.add(primaNetaUbicacion);

            // Desglose por cobertura
            List<DesgloseCoberturDoc> desgloseCobertur = coberturasUbicacion.getCoberturas().stream()
                .map(cob -> new DesgloseCoberturDoc(
                    cob.getCoberturaId(),
                    cob.getTasaBase().valor(),
                    cob.getSumaAsegurada().valor(),
                    cob.getTasaBase().valor().multiply(cob.getSumaAsegurada().valor())
                        .multiply(factors.factorTEV())
                        .multiply(factors.factorFHM())))
                .toList();

            desglose.add(new DesgloseUbicacionDoc(
                ubicacion.getCodigoPostal(),
                primaNetaUbicacion,
                desgloseCobertur));
        }

        // 7. Crear finanzas y marcar CALCULADA
        FinanzasDoc finanzas = FinanzasDoc.crear(primaNetaTotal, recargoComercial, desglose);
        cotizacion.marcarComoCalculada(finanzas);

        // 8. Guardar (transacción atómica)
        cotizacionRepo.save(cotizacion);

        // 9. Retornar respuesta
        return finanzas;
    }
}
