package com.sofka.coreOhs.domain.agent.port.out;

import com.sofka.coreOhs.domain.agent.model.Agent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

/**
 * Puerto de salida: contrato de persistencia para agentes.
 * Implementado por AgentJpaAdapter en la capa de infraestructura.
 */
public interface AgentRepositoryPort {

    Agent save(Agent agent);

    Optional<Agent> findById(UUID id);

    Optional<Agent> findByNumeroIdentificacion(String numeroIdentificacion);

    Page<Agent> findAllActivos(Pageable pageable);

    boolean existsByNumeroIdentificacion(String numeroIdentificacion);
}
