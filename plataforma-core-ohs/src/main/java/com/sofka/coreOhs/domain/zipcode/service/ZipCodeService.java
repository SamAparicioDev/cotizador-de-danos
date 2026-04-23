package com.sofka.coreOhs.domain.zipcode.service;

import com.sofka.coreOhs.domain.zipcode.exception.ZipCodeNoEncontradoException;
import com.sofka.coreOhs.domain.zipcode.model.ZipCode;
import com.sofka.coreOhs.domain.zipcode.port.in.CrearZipCodeUseCase;
import com.sofka.coreOhs.domain.zipcode.port.in.ObtenerZipCodeUseCase;
import com.sofka.coreOhs.domain.zipcode.port.out.ZipCodeRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ZipCodeService implements CrearZipCodeUseCase, ObtenerZipCodeUseCase {

    private final ZipCodeRepositoryPort zipCodeRepository;

    @Override
    public ZipCode crear(CrearZipCodeCommand command) {
        log.info("Creando codigo postal: {}", command.codigoPostal());
        // La validacion de 6 digitos ocurre en el VO CodigoPostal dentro de ZipCode.crear()
        ZipCode zipCode = ZipCode.crear(
                command.codigoPostal(),
                command.nivelZona(),
                command.colonia(),
                command.municipio(),
                command.estadoGeo()
        );
        return zipCodeRepository.save(zipCode);
    }

    @Override
    public ZipCode obtenerPorCodigoPostal(String codigoPostal) {
        return zipCodeRepository.findByCodigoPostal(codigoPostal)
                .orElseThrow(() -> new ZipCodeNoEncontradoException(codigoPostal));
    }

    @Override
    public Page<ZipCode> listarPorNivelZona(String nivelZona, Pageable pageable) {
        return zipCodeRepository.findByNivelZona(nivelZona, pageable);
    }

    @Override
    public ZipCode actualizar(String codigoPostal, String nivelZona,
                              String colonia, String municipio, String estadoGeo) {
        ZipCode zipCode = zipCodeRepository.findByCodigoPostal(codigoPostal)
                .orElseThrow(() -> new ZipCodeNoEncontradoException(codigoPostal));
        zipCode.actualizar(nivelZona, colonia, municipio, estadoGeo);
        return zipCodeRepository.save(zipCode);
    }
}
