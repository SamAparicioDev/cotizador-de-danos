package com.sofka.coreOhs.domain.agent.port.in;

import com.sofka.coreOhs.domain.agent.model.Agent;
import com.sofka.coreOhs.domain.agent.model.vo.TipoIdentificacion;

/**
 * Puerto de entrada: caso de uso para crear un nuevo agente asegurador.
 */
public interface CrearAgentUseCase {

    record CrearAgentCommand(
            String nombre,
            TipoIdentificacion tipoIdentificacion,
            String numeroIdentificacion,
            String email,
            String telefono
    ) {}

    Agent crear(CrearAgentCommand command);
}
