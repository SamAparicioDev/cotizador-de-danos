package com.sofka.cotizador.domain.port.out;

public interface ZipCodeLookupPort {
    ZipCodeInfo obtenerDatos(String codigoPostal);

    record ZipCodeInfo(String codigoPostal, String zonaTipo, String zonaNivel, String colonia, String municipio) {}
}
