package com.sofka.coreOhs.infrastructure.adapter.in.web;

import com.sofka.coreOhs.domain.agent.model.Agent;
import com.sofka.coreOhs.domain.agent.port.in.CrearAgentUseCase;
import com.sofka.coreOhs.domain.agent.port.in.CrearAgentUseCase.CrearAgentCommand;
import com.sofka.coreOhs.domain.agent.port.in.ObtenerAgentUseCase;
import com.sofka.coreOhs.infrastructure.adapter.in.web.dto.ActualizarAgentRequest;
import com.sofka.coreOhs.infrastructure.adapter.in.web.dto.AgentResponse;
import com.sofka.coreOhs.infrastructure.adapter.in.web.dto.CrearAgentRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/v1/agents")
@RequiredArgsConstructor
public class AgentController {

    private final CrearAgentUseCase crearAgentUseCase;
    private final ObtenerAgentUseCase obtenerAgentUseCase;

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<AgentResponse> crear(@Valid @RequestBody CrearAgentRequest request) {
        log.info("POST /v1/agents - nombre: {}", request.nombre());
        Agent agent = crearAgentUseCase.crear(new CrearAgentCommand(
                request.nombre(),
                request.tipoIdentificacion(),
                request.numeroIdentificacion(),
                request.email(),
                request.telefono()
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(agent));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AgentResponse> obtenerPorId(@PathVariable UUID id) {
        Agent agent = obtenerAgentUseCase.obtenerPorId(id);
        return ResponseEntity.ok(toResponse(agent));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Page<AgentResponse>> listar(
            @PageableDefault(size = 20, page = 0) Pageable pageable) {
        Page<AgentResponse> page = obtenerAgentUseCase.listarActivos(pageable).map(this::toResponse);
        return ResponseEntity.ok(page);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<AgentResponse> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody ActualizarAgentRequest request) {
        Agent agent;
        if (Boolean.FALSE.equals(request.activo())) {
            agent = obtenerAgentUseCase.desactivar(id);
        } else {
            agent = obtenerAgentUseCase.actualizar(id, request.nombre(), request.email(), request.telefono());
        }
        return ResponseEntity.ok(toResponse(agent));
    }

    private AgentResponse toResponse(Agent agent) {
        return new AgentResponse(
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
}
