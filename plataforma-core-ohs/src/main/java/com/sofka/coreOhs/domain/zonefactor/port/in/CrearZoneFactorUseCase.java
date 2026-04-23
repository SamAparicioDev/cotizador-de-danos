package com.sofka.coreOhs.domain.zonefactor.port.in;

import com.sofka.coreOhs.domain.zonefactor.model.ZoneFactor;

import java.math.BigDecimal;

public interface CrearZoneFactorUseCase {

    record CrearZoneFactorCommand(
            String nivelZona,
            BigDecimal factorTEV,
            BigDecimal factorFHM
    ) {}

    ZoneFactor crear(CrearZoneFactorCommand command);
}
