package com.sofka.coreOhs.infrastructure.adapter.out.persistence.repository;

import com.sofka.coreOhs.infrastructure.adapter.out.persistence.entity.AgentEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AgentJpaRepository extends JpaRepository<AgentEntity, UUID> {

    Optional<AgentEntity> findByNumeroIdentificacion(String numeroIdentificacion);

    Page<AgentEntity> findByActivoTrue(Pageable pageable);

    boolean existsByNumeroIdentificacion(String numeroIdentificacion);
}
