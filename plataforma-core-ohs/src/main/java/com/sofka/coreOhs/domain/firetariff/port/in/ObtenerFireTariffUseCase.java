package com.sofka.coreOhs.domain.firetariff.port.in;

import com.sofka.coreOhs.domain.firetariff.model.FireTariff;

import java.math.BigDecimal;
import java.util.List;

public interface ObtenerFireTariffUseCase {

    FireTariff obtenerPorClave(String claveIncendio);

    List<FireTariff> listarTodos();

    FireTariff actualizarTasa(String claveIncendio, BigDecimal nuevaTasa, String descripcion);
}
