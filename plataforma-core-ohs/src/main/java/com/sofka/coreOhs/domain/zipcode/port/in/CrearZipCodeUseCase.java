package com.sofka.coreOhs.domain.zipcode.port.in;

import com.sofka.coreOhs.domain.zipcode.model.ZipCode;

public interface CrearZipCodeUseCase {

    record CrearZipCodeCommand(
            String codigoPostal,
            String nivelZona,
            String colonia,
            String municipio,
            String estadoGeo
    ) {}

    ZipCode crear(CrearZipCodeCommand command);
}
