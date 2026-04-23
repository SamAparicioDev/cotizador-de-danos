package com.sofka.coreOhs.infrastructure.adapter.out.persistence.mapper;

import com.sofka.coreOhs.domain.agent.model.Agent;
import com.sofka.coreOhs.infrastructure.adapter.out.persistence.entity.AgentEntity;
import org.springframework.stereotype.Component;

@Component
public class AgentMapper {

    public AgentEntity toEntity(Agent agent) {
        return new AgentEntity(
                agent.getId(),
                agent.getNombre(),
                agent.getTipoIdentificacion(),
                agent.getNumeroIdentificacion(),
                agent.getEmail(),
                agent.getTelefono(),
                agent.isActivo(),
                agent.getCreatedAt(),
                agent.getUpdatedAt()
        );
    }

    public Agent toDomain(AgentEntity entity) {
        return Agent.reconstituir(
                entity.getId(),
                entity.getNombre(),
                entity.getTipoIdentificacion(),
                entity.getNumeroIdentificacion(),
                entity.getEmail(),
                entity.getTelefono(),
                entity.getActivo(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
