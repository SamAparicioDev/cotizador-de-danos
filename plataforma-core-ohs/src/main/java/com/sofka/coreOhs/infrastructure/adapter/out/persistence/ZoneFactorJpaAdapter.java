package com.sofka.coreOhs.infrastructure.adapter.out.persistence;

import com.sofka.coreOhs.domain.zonefactor.model.ZoneFactor;
import com.sofka.coreOhs.domain.zonefactor.port.out.ZoneFactorRepositoryPort;
import com.sofka.coreOhs.infrastructure.adapter.out.persistence.mapper.ZoneFactorMapper;
import com.sofka.coreOhs.infrastructure.adapter.out.persistence.repository.ZoneFactorJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ZoneFactorJpaAdapter implements ZoneFactorRepositoryPort {

    private final ZoneFactorJpaRepository jpaRepository;
    private final ZoneFactorMapper mapper;

    @Override
    public ZoneFactor save(ZoneFactor factor) {
        var entity = mapper.toEntity(factor);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<ZoneFactor> findByNivelZona(String nivelZona) {
        return jpaRepository.findById(nivelZona).map(mapper::toDomain);
    }

    @Override
    public List<ZoneFactor> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }
}
