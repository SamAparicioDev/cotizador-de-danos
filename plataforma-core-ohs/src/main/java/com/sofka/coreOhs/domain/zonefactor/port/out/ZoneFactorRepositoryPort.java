package com.sofka.coreOhs.domain.zonefactor.port.out;

import com.sofka.coreOhs.domain.zonefactor.model.ZoneFactor;

import java.util.List;
import java.util.Optional;

public interface ZoneFactorRepositoryPort {

    ZoneFactor save(ZoneFactor factor);

    Optional<ZoneFactor> findByNivelZona(String nivelZona);

    List<ZoneFactor> findAll();
}
