package com.sofka.coreOhs.domain.firetariff.port.out;

import com.sofka.coreOhs.domain.firetariff.model.FireTariff;

import java.util.List;
import java.util.Optional;

public interface FireTariffRepositoryPort {

    FireTariff save(FireTariff tariff);

    Optional<FireTariff> findByClaveIncendio(String claveIncendio);

    List<FireTariff> findAll();

    boolean existsByClaveIncendio(String claveIncendio);
}
