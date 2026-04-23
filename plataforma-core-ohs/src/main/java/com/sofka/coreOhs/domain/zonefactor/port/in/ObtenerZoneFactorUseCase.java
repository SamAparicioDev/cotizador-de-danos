package com.sofka.coreOhs.domain.zonefactor.port.in;

import com.sofka.coreOhs.domain.zonefactor.model.ZoneFactor;

import java.math.BigDecimal;
import java.util.List;

public interface ObtenerZoneFactorUseCase {

    ZoneFactor obtenerPorNivel(String nivelZona);

    List<ZoneFactor> listarTodos();

    ZoneFactor actualizar(String nivelZona, BigDecimal factorTEV, BigDecimal factorFHM);
}
