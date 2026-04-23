package com.sofka.coreOhs.infrastructure.adapter.in.web;

import com.sofka.coreOhs.domain.zonefactor.model.ZoneFactor;
import com.sofka.coreOhs.domain.zonefactor.port.in.CrearZoneFactorUseCase;
import com.sofka.coreOhs.domain.zonefactor.port.in.CrearZoneFactorUseCase.CrearZoneFactorCommand;
import com.sofka.coreOhs.domain.zonefactor.port.in.ObtenerZoneFactorUseCase;
import com.sofka.coreOhs.infrastructure.adapter.in.web.dto.ActualizarZoneFactorRequest;
import com.sofka.coreOhs.infrastructure.adapter.in.web.dto.CrearZoneFactorRequest;
import com.sofka.coreOhs.infrastructure.adapter.in.web.dto.ZoneFactorResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/v1/zone-factors")
@RequiredArgsConstructor
public class ZoneFactorController {

    private final CrearZoneFactorUseCase crearZoneFactorUseCase;
    private final ObtenerZoneFactorUseCase obtenerZoneFactorUseCase;

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ZoneFactorResponse> crear(@Valid @RequestBody CrearZoneFactorRequest request) {
        log.info("POST /v1/zone-factors - nivel: {}", request.nivelZona());
        ZoneFactor factor = crearZoneFactorUseCase.crear(new CrearZoneFactorCommand(
                request.nivelZona(),
                request.factorTev(),
                request.factorFhm()
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(factor));
    }

    @GetMapping("/{nivelZona}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ZoneFactorResponse> obtener(@PathVariable String nivelZona) {
        ZoneFactor factor = obtenerZoneFactorUseCase.obtenerPorNivel(nivelZona);
        return ResponseEntity.ok(toResponse(factor));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ZoneFactorResponse>> listarTodos() {
        List<ZoneFactorResponse> factors = obtenerZoneFactorUseCase.listarTodos()
                .stream().map(this::toResponse).toList();
        return ResponseEntity.ok(factors);
    }

    @PutMapping("/{nivelZona}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ZoneFactorResponse> actualizar(
            @PathVariable String nivelZona,
            @Valid @RequestBody ActualizarZoneFactorRequest request) {
        ZoneFactor factor = obtenerZoneFactorUseCase.actualizar(
                nivelZona,
                request.factorTev(),
                request.factorFhm()
        );
        return ResponseEntity.ok(toResponse(factor));
    }

    private ZoneFactorResponse toResponse(ZoneFactor factor) {
        return new ZoneFactorResponse(
                factor.getNivelZona(),
                factor.getFactorTEV(),
                factor.getFactorFHM(),
                factor.getUpdatedAt()
        );
    }
}
