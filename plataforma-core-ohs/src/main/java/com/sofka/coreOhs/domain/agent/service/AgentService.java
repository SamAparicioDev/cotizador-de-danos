package com.sofka.coreOhs.domain.agent.service;

import com.sofka.coreOhs.domain.agent.exception.AgentNoEncontradoException;
import com.sofka.coreOhs.domain.agent.exception.AgentYaExisteException;
import com.sofka.coreOhs.domain.agent.model.Agent;
import com.sofka.coreOhs.domain.agent.port.in.CrearAgentUseCase;
import com.sofka.coreOhs.domain.agent.port.in.ObtenerAgentUseCase;
import com.sofka.coreOhs.domain.agent.port.out.AgentRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Servicio de dominio para gestion de agentes aseguradores.
 * Implementa CrearAgentUseCase y ObtenerAgentUseCase.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AgentService implements CrearAgentUseCase, ObtenerAgentUseCase {

    private final AgentRepositoryPort agentRepository;

    @Override
    public Agent crear(CrearAgentCommand command) {
        log.info("Creando agente con numero_identificacion: {}", command.numeroIdentificacion());

        if (agentRepository.existsByNumeroIdentificacion(command.numeroIdentificacion())) {
            throw new AgentYaExisteException(command.numeroIdentificacion());
        }

        Agent agent = Agent.crear(
                command.nombre(),
                command.tipoIdentificacion(),
                command.numeroIdentificacion(),
                command.email(),
                command.telefono()
        );

        Agent saved = agentRepository.save(agent);
        log.info("Agente creado con id: {}", saved.getId());
        return saved;
    }

    @Override
    public Agent obtenerPorId(UUID id) {
        return agentRepository.findById(id)
                .orElseThrow(() -> new AgentNoEncontradoException(id));
    }

    @Override
    public Page<Agent> listarActivos(Pageable pageable) {
        return agentRepository.findAllActivos(pageable);
    }

    @Override
    public Agent actualizar(UUID id, String nombre, String email, String telefono) {
        Agent agent = agentRepository.findById(id)
                .orElseThrow(() -> new AgentNoEncontradoException(id));

        agent.actualizar(nombre, email, telefono);
        return agentRepository.save(agent);
    }

    @Override
    public Agent desactivar(UUID id) {
        Agent agent = agentRepository.findById(id)
                .orElseThrow(() -> new AgentNoEncontradoException(id));

        agent.desactivar();
        return agentRepository.save(agent);
    }
}
