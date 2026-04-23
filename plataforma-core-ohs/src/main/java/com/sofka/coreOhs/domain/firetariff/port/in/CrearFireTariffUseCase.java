package com.sofka.coreOhs.domain.firetariff.port.in;

import com.sofka.coreOhs.domain.firetariff.model.FireTariff;

import java.math.BigDecimal;

public interface CrearFireTariffUseCase {

    record CrearFireTariffCommand(
            String claveIncendio,
            BigDecimal tasaBase,
            String descripcion
    ) {}

    FireTariff crear(CrearFireTariffCommand command);
}
