package com.sofka.coreOhs.infrastructure.adapter.out.persistence;

import com.sofka.coreOhs.domain.firetariff.model.FireTariff;
import com.sofka.coreOhs.domain.firetariff.port.out.FireTariffRepositoryPort;
import com.sofka.coreOhs.infrastructure.adapter.out.persistence.mapper.FireTariffMapper;
import com.sofka.coreOhs.infrastructure.adapter.out.persistence.repository.FireTariffJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FireTariffJpaAdapter implements FireTariffRepositoryPort {

    private final FireTariffJpaRepository jpaRepository;
    private final FireTariffMapper mapper;

    @Override
    public FireTariff save(FireTariff tariff) {
        var entity = mapper.toEntity(tariff);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<FireTariff> findByClaveIncendio(String claveIncendio) {
        return jpaRepository.findById(claveIncendio).map(mapper::toDomain);
    }

    @Override
    public List<FireTariff> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existsByClaveIncendio(String claveIncendio) {
        return jpaRepository.existsById(claveIncendio);
    }
}
