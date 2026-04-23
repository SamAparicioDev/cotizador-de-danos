package com.sofka.coreOhs.infrastructure.adapter.out.persistence;

import com.sofka.coreOhs.domain.agent.model.Agent;
import com.sofka.coreOhs.domain.agent.port.out.AgentRepositoryPort;
import com.sofka.coreOhs.infrastructure.adapter.out.persistence.mapper.AgentMapper;
import com.sofka.coreOhs.infrastructure.adapter.out.persistence.repository.AgentJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AgentJpaAdapter implements AgentRepositoryPort {

    private final AgentJpaRepository jpaRepository;
    private final AgentMapper mapper;

    @Override
    public Agent save(Agent agent) {
        var entity = mapper.toEntity(agent);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<Agent> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Agent> findByNumeroIdentificacion(String numeroIdentificacion) {
        return jpaRepository.findByNumeroIdentificacion(numeroIdentificacion).map(mapper::toDomain);
    }

    @Override
    public Page<Agent> findAllActivos(Pageable pageable) {
        return jpaRepository.findByActivoTrue(pageable).map(mapper::toDomain);
    }

    @Override
    public boolean existsByNumeroIdentificacion(String numeroIdentificacion) {
        return jpaRepository.existsByNumeroIdentificacion(numeroIdentificacion);
    }
}
