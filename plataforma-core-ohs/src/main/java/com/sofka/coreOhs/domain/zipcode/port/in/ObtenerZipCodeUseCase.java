package com.sofka.coreOhs.domain.zipcode.port.in;

import com.sofka.coreOhs.domain.zipcode.model.ZipCode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ObtenerZipCodeUseCase {

    ZipCode obtenerPorCodigoPostal(String codigoPostal);

    Page<ZipCode> listarPorNivelZona(String nivelZona, Pageable pageable);

    ZipCode actualizar(String codigoPostal, String nivelZona,
                       String colonia, String municipio, String estadoGeo);
}
