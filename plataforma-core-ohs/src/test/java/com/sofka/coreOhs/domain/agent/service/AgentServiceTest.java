package com.sofka.coreOhs.domain.agent.service;

import com.sofka.coreOhs.domain.agent.exception.AgentNoEncontradoException;
import com.sofka.coreOhs.domain.agent.exception.AgentYaExisteException;
import com.sofka.coreOhs.domain.agent.model.Agent;
import com.sofka.coreOhs.domain.agent.model.vo.TipoIdentificacion;
import com.sofka.coreOhs.domain.agent.port.in.CrearAgentUseCase.CrearAgentCommand;
import com.sofka.coreOhs.domain.agent.port.out.AgentRepositoryPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * HU-07-001: Gestionar agentes aseguradores.
 * Tests unitarios de AgentService — sin Spring, sin DB.
 */
@ExtendWith(MockitoExtension.class)
class AgentServiceTest {

    @Mock
    private AgentRepositoryPort agentRepository;

    @InjectMocks
    private AgentService agentService;

    // =====================================================================
    // Escenario: Crear agente nuevo — GREEN path
    // =====================================================================
    @Test
    @DisplayName("crear_conDatosValidos_retornaAgentePersistido")
    void crear_conDatosValidos_retornaAgentePersistido() {
        // GIVEN
        var command = new CrearAgentCommand(
                "Juan Perez",
                TipoIdentificacion.CC,
                "1234567890",
                "juan@broker.com",
                "+573001234567"
        );
        when(agentRepository.existsByNumeroIdentificacion("1234567890")).thenReturn(false);
        Agent agentGuardado = Agent.crear("Juan Perez", TipoIdentificacion.CC,
                "1234567890", "juan@broker.com", "+573001234567");
        when(agentRepository.save(any(Agent.class))).thenReturn(agentGuardado);

        // WHEN
        Agent result = agentService.crear(command);

        // THEN
        assertThat(result.getId()).isNotNull();
        assertThat(result.getNombre()).isEqualTo("Juan Perez");
        assertThat(result.isActivo()).isTrue();
        verify(agentRepository).save(any(Agent.class));
    }

    // =====================================================================
    // Escenario: Error: numero_identificacion UNIQUE (duplicado)
    // =====================================================================
    @Test
    @DisplayName("crear_conNumeroIdentificacionDuplicado_lanzaAgentYaExisteException")
    void crear_conNumeroIdentificacionDuplicado_lanzaAgentYaExisteException() {
        // GIVEN
        var command = new CrearAgentCommand(
                "Ana Lopez", TipoIdentificacion.CC,
                "1234567890", "ana@broker.com", null
        );
        when(agentRepository.existsByNumeroIdentificacion("1234567890")).thenReturn(true);

        // WHEN / THEN
        assertThatThrownBy(() -> agentService.crear(command))
                .isInstanceOf(AgentYaExisteException.class)
                .hasMessageContaining("1234567890");
    }

    // =====================================================================
    // Escenario: Buscar agente por ID — encontrado
    // =====================================================================
    @Test
    @DisplayName("obtenerPorId_existente_retornaAgent")
    void obtenerPorId_existente_retornaAgent() {
        // GIVEN
        UUID id = UUID.randomUUID();
        Agent agent = Agent.reconstituir(id, "Juan", TipoIdentificacion.CC,
                "123", "j@e.com", null, true, Instant.now(), Instant.now());
        when(agentRepository.findById(id)).thenReturn(Optional.of(agent));

        // WHEN
        Agent result = agentService.obtenerPorId(id);

        // THEN
        assertThat(result.getId()).isEqualTo(id);
    }

    // =====================================================================
    // Escenario: Buscar agente por ID — no encontrado
    // =====================================================================
    @Test
    @DisplayName("obtenerPorId_noExistente_lanzaAgentNoEncontradoException")
    void obtenerPorId_noExistente_lanzaAgentNoEncontradoException() {
        // GIVEN
        UUID id = UUID.randomUUID();
        when(agentRepository.findById(id)).thenReturn(Optional.empty());

        // WHEN / THEN
        assertThatThrownBy(() -> agentService.obtenerPorId(id))
                .isInstanceOf(AgentNoEncontradoException.class);
    }

    // =====================================================================
    // Escenario: Listar agentes — solo activos
    // =====================================================================
    @Test
    @DisplayName("listarActivos_retornaSoloAgentesActivos")
    void listarActivos_retornaSoloAgentesActivos() {
        // GIVEN
        var pageable = PageRequest.of(0, 20);
        var agentes = List.of(
                Agent.crear("A1", TipoIdentificacion.CC, "001", "a1@e.com", null),
                Agent.crear("A2", TipoIdentificacion.NIT, "002", "a2@e.com", null)
        );
        when(agentRepository.findAllActivos(pageable))
                .thenReturn(new PageImpl<>(agentes, pageable, 2));

        // WHEN
        var page = agentService.listarActivos(pageable);

        // THEN
        assertThat(page.getContent()).hasSize(2);
        assertThat(page.getContent()).allMatch(Agent::isActivo);
    }

    // =====================================================================
    // Escenario: Desactivar agente (soft delete)
    // =====================================================================
    @Test
    @DisplayName("desactivar_agentActivo_retornaAgentInactivo")
    void desactivar_agentActivo_retornaAgentInactivo() {
        // GIVEN
        UUID id = UUID.randomUUID();
        Agent agent = Agent.reconstituir(id, "Juan", TipoIdentificacion.CC,
                "123", "j@e.com", null, true, Instant.now(), Instant.now());
        when(agentRepository.findById(id)).thenReturn(Optional.of(agent));

        // El captor nos permite verificar el estado del agent antes de guardarlo
        ArgumentCaptor<Agent> captor = ArgumentCaptor.forClass(Agent.class);
        when(agentRepository.save(captor.capture())).thenAnswer(inv -> inv.getArgument(0));

        // WHEN
        Agent result = agentService.desactivar(id);

        // THEN
        assertThat(result.isActivo()).isFalse();
        assertThat(captor.getValue().isActivo()).isFalse();
    }

    // =====================================================================
    // Escenario: Actualizar agente
    // =====================================================================
    @Test
    @DisplayName("actualizar_agentExistente_retornaAgentActualizado")
    void actualizar_agentExistente_retornaAgentActualizado() {
        // GIVEN
        UUID id = UUID.randomUUID();
        Agent agent = Agent.reconstituir(id, "Juan", TipoIdentificacion.CC,
                "123", "viejo@e.com", "111", true, Instant.now(), Instant.now());
        when(agentRepository.findById(id)).thenReturn(Optional.of(agent));
        when(agentRepository.save(any(Agent.class))).thenAnswer(inv -> inv.getArgument(0));

        // WHEN
        Agent result = agentService.actualizar(id, "Juan Actualizado", "nuevo@e.com", "999");

        // THEN
        assertThat(result.getNombre()).isEqualTo("Juan Actualizado");
        assertThat(result.getEmail()).isEqualTo("nuevo@e.com");
    }
}
