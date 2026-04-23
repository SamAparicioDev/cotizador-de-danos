package com.sofka.coreOhs.domain.zipcode.port.out;

import com.sofka.coreOhs.domain.zipcode.model.ZipCode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface ZipCodeRepositoryPort {

    ZipCode save(ZipCode zipCode);

    Optional<ZipCode> findByCodigoPostal(String codigoPostal);

    Page<ZipCode> findByNivelZona(String nivelZona, Pageable pageable);

    boolean existsByCodigoPostal(String codigoPostal);
}
