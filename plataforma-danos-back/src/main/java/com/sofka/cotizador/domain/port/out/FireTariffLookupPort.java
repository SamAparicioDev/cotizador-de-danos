package com.sofka.cotizador.domain.port.out;

import java.math.BigDecimal;

public interface FireTariffLookupPort {
    BigDecimal obtenerTasaIncendio(String claveIncendio);
}
