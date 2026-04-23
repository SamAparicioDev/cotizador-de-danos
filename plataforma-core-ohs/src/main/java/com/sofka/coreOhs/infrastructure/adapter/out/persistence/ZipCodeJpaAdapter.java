package com.sofka.coreOhs.infrastructure.adapter.out.persistence;

import com.sofka.coreOhs.domain.zipcode.model.ZipCode;
import com.sofka.coreOhs.domain.zipcode.port.out.ZipCodeRepositoryPort;
import com.sofka.coreOhs.infrastructure.adapter.out.persistence.mapper.ZipCodeMapper;
import com.sofka.coreOhs.infrastructure.adapter.out.persistence.repository.ZipCodeJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ZipCodeJpaAdapter implements ZipCodeRepositoryPort {

    private final ZipCodeJpaRepository jpaRepository;
    private final ZipCodeMapper mapper;

    @Override
    public ZipCode save(ZipCode zipCode) {
        var entity = mapper.toEntity(zipCode);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<ZipCode> findByCodigoPostal(String codigoPostal) {
        return jpaRepository.findById(codigoPostal).map(mapper::toDomain);
    }

    @Override
    public Page<ZipCode> findByNivelZona(String nivelZona, Pageable pageable) {
        return jpaRepository.findByNivelZona(nivelZona, pageable).map(mapper::toDomain);
    }

    @Override
    public boolean existsByCodigoPostal(String codigoPostal) {
        return jpaRepository.existsById(codigoPostal);
    }
}
