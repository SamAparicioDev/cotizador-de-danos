package com.sofka.coreOhs.domain.firetariff.service;

import com.sofka.coreOhs.domain.firetariff.exception.FireTariffNoEncontradaException;
import com.sofka.coreOhs.domain.firetariff.model.FireTariff;
import com.sofka.coreOhs.domain.firetariff.port.in.CrearFireTariffUseCase;
import com.sofka.coreOhs.domain.firetariff.port.in.ObtenerFireTariffUseCase;
import com.sofka.coreOhs.domain.firetariff.port.out.FireTariffRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FireTariffService implements CrearFireTariffUseCase, ObtenerFireTariffUseCase {

    private final FireTariffRepositoryPort fireTariffRepository;

    @Override
    public FireTariff crear(CrearFireTariffCommand command) {
        log.info("Creando tarifa de incendio: {}", command.claveIncendio());
        // FireTariff.crear() valida tasaBase > 0
        FireTariff tariff = FireTariff.crear(
                command.claveIncendio(),
                command.tasaBase(),
                command.descripcion()
        );
        return fireTariffRepository.save(tariff);
    }

    @Override
    public FireTariff obtenerPorClave(String claveIncendio) {
        return fireTariffRepository.findByClaveIncendio(claveIncendio)
                .orElseThrow(() -> new FireTariffNoEncontradaException(claveIncendio));
    }

    @Override
    public List<FireTariff> listarTodos() {
        return fireTariffRepository.findAll();
    }

    @Override
    public FireTariff actualizarTasa(String claveIncendio, BigDecimal nuevaTasa, String descripcion) {
        FireTariff tariff = fireTariffRepository.findByClaveIncendio(claveIncendio)
                .orElseThrow(() -> new FireTariffNoEncontradaException(claveIncendio));
        tariff.actualizarTasa(nuevaTasa, descripcion);
        return fireTariffRepository.save(tariff);
    }
}
