package com.sofka.coreOhs.domain.agent.port.in;

import com.sofka.coreOhs.domain.agent.model.Agent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

/**
 * Puerto de entrada: casos de uso para consultar y actualizar agentes.
 */
public interface ObtenerAgentUseCase {

    Agent obtenerPorId(UUID id);

    Page<Agent> listarActivos(Pageable pageable);

    Agent actualizar(UUID id, String nombre, String email, String telefono);

    Agent desactivar(UUID id);
}
