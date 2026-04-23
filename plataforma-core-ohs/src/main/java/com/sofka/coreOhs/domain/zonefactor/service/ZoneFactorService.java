package com.sofka.coreOhs.domain.zonefactor.service;

import com.sofka.coreOhs.domain.zonefactor.exception.ZoneFactorNoEncontradoException;
import com.sofka.coreOhs.domain.zonefactor.model.ZoneFactor;
import com.sofka.coreOhs.domain.zonefactor.port.in.CrearZoneFactorUseCase;
import com.sofka.coreOhs.domain.zonefactor.port.in.ObtenerZoneFactorUseCase;
import com.sofka.coreOhs.domain.zonefactor.port.out.ZoneFactorRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ZoneFactorService implements CrearZoneFactorUseCase, ObtenerZoneFactorUseCase {

    private final ZoneFactorRepositoryPort zoneFactorRepository;

    @Override
    public ZoneFactor crear(CrearZoneFactorCommand command) {
        log.info("Creando factor de zona: {}", command.nivelZona());
        // ZoneFactor.crear() valida factorTEV > 0 y factorFHM > 0
        ZoneFactor factor = ZoneFactor.crear(
                command.nivelZona(),
                command.factorTEV(),
                command.factorFHM()
        );
        return zoneFactorRepository.save(factor);
    }

    @Override
    public ZoneFactor obtenerPorNivel(String nivelZona) {
        return zoneFactorRepository.findByNivelZona(nivelZona)
                .orElseThrow(() -> new ZoneFactorNoEncontradoException(nivelZona));
    }

    @Override
    public List<ZoneFactor> listarTodos() {
        return zoneFactorRepository.findAll();
    }

    @Override
    public ZoneFactor actualizar(String nivelZona, BigDecimal factorTEV, BigDecimal factorFHM) {
        ZoneFactor factor = zoneFactorRepository.findByNivelZona(nivelZona)
                .orElseThrow(() -> new ZoneFactorNoEncontradoException(nivelZona));
        factor.actualizar(factorTEV, factorFHM);
        return zoneFactorRepository.save(factor);
    }
}
