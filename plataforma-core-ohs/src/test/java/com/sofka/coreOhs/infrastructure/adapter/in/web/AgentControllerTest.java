package com.sofka.coreOhs.infrastructure.adapter.in.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sofka.coreOhs.domain.agent.exception.AgentYaExisteException;
import com.sofka.coreOhs.domain.agent.model.Agent;
import com.sofka.coreOhs.domain.agent.model.vo.TipoIdentificacion;
import com.sofka.coreOhs.domain.agent.port.in.CrearAgentUseCase;
import com.sofka.coreOhs.domain.agent.port.in.ObtenerAgentUseCase;
import com.sofka.coreOhs.infrastructure.adapter.in.web.dto.CrearAgentRequest;
import com.sofka.coreOhs.infrastructure.config.GlobalExceptionHandler;
import com.sofka.coreOhs.infrastructure.config.security.JwtAuthFilter;
import com.sofka.coreOhs.infrastructure.config.security.JwtService;
import com.sofka.coreOhs.infrastructure.config.security.SecurityConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * HU-07-001: Tests de integración del AgentController.
 * HU-07-005: Tests de seguridad JWT.
 */
@WebMvcTest(AgentController.class)
@Import({SecurityConfig.class, JwtAuthFilter.class, GlobalExceptionHandler.class})
class AgentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CrearAgentUseCase crearAgentUseCase;

    @MockBean
    private ObtenerAgentUseCase obtenerAgentUseCase;

    @MockBean
    private JwtService jwtService;

    // =====================================================================
    // Escenario: Crear agente nuevo — 201 Created (ADMINISTRADOR)
    // =====================================================================
    @Test
    @DisplayName("POST /v1/agents con ADMINISTRADOR retorna 201")
    void postAgents_conRolAdministrador_retorna201() throws Exception {
        // GIVEN
        var request = new CrearAgentRequest("Juan Perez", TipoIdentificacion.CC,
                "1234567890", "juan@broker.com", "+573001234567");
        UUID agentId = UUID.randomUUID();
        Agent agentCreado = Agent.reconstituir(agentId, "Juan Perez", TipoIdentificacion.CC,
                "1234567890", "juan@broker.com", "+573001234567", true, Instant.now(), Instant.now());

        String token = TestJwtHelper.generateToken("ADMINISTRADOR");
        when(jwtService.isExpired(any())).thenReturn(false);
        when(jwtService.isValid(any())).thenReturn(true);
        when(jwtService.extractRole(any())).thenReturn("ADMINISTRADOR");
        when(jwtService.extractSubject(any())).thenReturn("admin-user");
        when(crearAgentUseCase.crear(any())).thenReturn(agentCreado);

        // WHEN / THEN
        mockMvc.perform(post("/v1/agents")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.nombre").value("Juan Perez"))
                .andExpect(jsonPath("$.activo").value(true));
    }

    // =====================================================================
    // Escenario: Error — usuario sin rol ADMINISTRADOR retorna 403
    // =====================================================================
    @Test
    @DisplayName("POST /v1/agents con EJECUTIVO_CUENTA retorna 403")
    void postAgents_conRolEjecutivoCuenta_retorna403() throws Exception {
        // GIVEN
        var request = new CrearAgentRequest("Juan", TipoIdentificacion.CC,
                "999", "j@e.com", null);
        String token = TestJwtHelper.generateToken("EJECUTIVO_CUENTA");

        when(jwtService.isExpired(any())).thenReturn(false);
        when(jwtService.isValid(any())).thenReturn(true);
        when(jwtService.extractRole(any())).thenReturn("EJECUTIVO_CUENTA");
        when(jwtService.extractSubject(any())).thenReturn("exec-user");

        // WHEN / THEN
        mockMvc.perform(post("/v1/agents")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    // =====================================================================
    // Escenario: Sin token retorna 401
    // =====================================================================
    @Test
    @DisplayName("POST /v1/agents sin token retorna 401")
    void postAgents_sinToken_retorna401() throws Exception {
        // GIVEN
        var request = new CrearAgentRequest("Juan", TipoIdentificacion.CC,
                "999", "j@e.com", null);

        // WHEN / THEN
        mockMvc.perform(post("/v1/agents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    // =====================================================================
    // Escenario: GET /v1/agents/{id} retorna 200
    // =====================================================================
    @Test
    @DisplayName("GET /v1/agents/{id} con EJECUTIVO_CUENTA retorna 200")
    void getAgentById_conEjecutivoCuenta_retorna200() throws Exception {
        // GIVEN
        UUID id = UUID.randomUUID();
        Agent agent = Agent.reconstituir(id, "Juan", TipoIdentificacion.CC,
                "123", "j@e.com", null, true, Instant.now(), Instant.now());

        String token = TestJwtHelper.generateToken("EJECUTIVO_CUENTA");
        when(jwtService.isExpired(any())).thenReturn(false);
        when(jwtService.isValid(any())).thenReturn(true);
        when(jwtService.extractRole(any())).thenReturn("EJECUTIVO_CUENTA");
        when(jwtService.extractSubject(any())).thenReturn("exec-user");
        when(obtenerAgentUseCase.obtenerPorId(id)).thenReturn(agent);

        // WHEN / THEN
        mockMvc.perform(get("/v1/agents/{id}", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()));
    }

    // =====================================================================
    // Escenario: GET /v1/agents?page=0&size=20 retorna paginado
    // =====================================================================
    @Test
    @DisplayName("GET /v1/agents retorna Page paginado")
    void getAgents_retornaPagePaginado() throws Exception {
        // GIVEN
        var agentes = List.of(
                Agent.crear("A1", TipoIdentificacion.CC, "001", "a1@e.com", null),
                Agent.crear("A2", TipoIdentificacion.NIT, "002", "a2@e.com", null)
        );
        String token = TestJwtHelper.generateToken("EJECUTIVO_CUENTA");
        when(jwtService.isExpired(any())).thenReturn(false);
        when(jwtService.isValid(any())).thenReturn(true);
        when(jwtService.extractRole(any())).thenReturn("EJECUTIVO_CUENTA");
        when(jwtService.extractSubject(any())).thenReturn("exec-user");
        when(obtenerAgentUseCase.listarActivos(any(Pageable.class)))
                .thenReturn(new PageImpl<>(agentes));

        // WHEN / THEN
        mockMvc.perform(get("/v1/agents")
                        .header("Authorization", "Bearer " + token)
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(2));
    }

    // =====================================================================
    // Escenario: Token expirado retorna 401
    // =====================================================================
    @Test
    @DisplayName("GET /v1/agents con token expirado retorna 401")
    void getAgents_conTokenExpirado_retorna401() throws Exception {
        // GIVEN
        String expiredToken = TestJwtHelper.generateExpiredToken("ADMINISTRADOR");
        when(jwtService.isExpired(any())).thenReturn(true);

        // WHEN / THEN
        mockMvc.perform(get("/v1/agents")
                        .header("Authorization", "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized());
    }

    // =====================================================================
    // Escenario: Crear agente duplicado retorna 409
    // =====================================================================
    @Test
    @DisplayName("POST /v1/agents duplicado retorna 409 Conflict")
    void postAgents_duplicado_retorna409() throws Exception {
        // GIVEN
        var request = new CrearAgentRequest("Juan", TipoIdentificacion.CC,
                "1234567890", "juan@broker.com", null);
        String token = TestJwtHelper.generateToken("ADMINISTRADOR");

        when(jwtService.isExpired(any())).thenReturn(false);
        when(jwtService.isValid(any())).thenReturn(true);
        when(jwtService.extractRole(any())).thenReturn("ADMINISTRADOR");
        when(jwtService.extractSubject(any())).thenReturn("admin-user");
        when(crearAgentUseCase.crear(any()))
                .thenThrow(new AgentYaExisteException("1234567890"));

        // WHEN / THEN
        mockMvc.perform(post("/v1/agents")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }
}
