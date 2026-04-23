package com.sofka.coreOhs.infrastructure.adapter.in.web;

import com.sofka.coreOhs.domain.firetariff.model.FireTariff;
import com.sofka.coreOhs.domain.firetariff.port.in.CrearFireTariffUseCase;
import com.sofka.coreOhs.domain.firetariff.port.in.CrearFireTariffUseCase.CrearFireTariffCommand;
import com.sofka.coreOhs.domain.firetariff.port.in.ObtenerFireTariffUseCase;
import com.sofka.coreOhs.infrastructure.adapter.in.web.dto.ActualizarFireTariffRequest;
import com.sofka.coreOhs.infrastructure.adapter.in.web.dto.CrearFireTariffRequest;
import com.sofka.coreOhs.infrastructure.adapter.in.web.dto.FireTariffResponse;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/v1/tariffs/fire")
@RequiredArgsConstructor
public class FireTariffController {

    private final CrearFireTariffUseCase crearFireTariffUseCase;
    private final ObtenerFireTariffUseCase obtenerFireTariffUseCase;

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<FireTariffResponse> crear(@Valid @RequestBody CrearFireTariffRequest request) {
        log.info("POST /v1/tariffs/fire - clave: {}", request.claveIncendio());
        FireTariff tariff = crearFireTariffUseCase.crear(new CrearFireTariffCommand(
                request.claveIncendio(),
                request.tasaBase(),
                request.descripcion()
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(tariff));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<FireTariffResponse>> listar() {
        List<FireTariffResponse> tariffs = obtenerFireTariffUseCase.listarTodos()
                .stream().map(this::toResponse).toList();
        return ResponseEntity.ok(tariffs);
    }

    @GetMapping("/{claveIncendio}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<FireTariffResponse> obtenerPorClave(@PathVariable String claveIncendio) {
        FireTariff tariff = obtenerFireTariffUseCase.obtenerPorClave(claveIncendio);
        return ResponseEntity.ok(toResponse(tariff));
    }

    /**
     * GET /v1/tariffs/fire?clave_incendio={clave}
     * Endpoint alternativo con query param para compatibilidad con plataforma-danos-back.
     * SPEC-005: CRITERIO-2.1
     */
    @GetMapping(params = "clave_incendio")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<FireTariffResponse> obtenerPorClaveParam(
            @RequestParam("clave_incendio") String claveIncendio) {
        FireTariff tariff = obtenerFireTariffUseCase.obtenerPorClave(claveIncendio);
        return ResponseEntity.ok(toResponse(tariff));
    }

    @PutMapping("/{claveIncendio}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<FireTariffResponse> actualizar(
            @PathVariable String claveIncendio,
            @Valid @RequestBody ActualizarFireTariffRequest request) {
        FireTariff tariff = obtenerFireTariffUseCase.actualizarTasa(
                claveIncendio,
                request.tasaBase(),
                request.descripcion()
        );
        return ResponseEntity.ok(toResponse(tariff));
    }

    private FireTariffResponse toResponse(FireTariff tariff) {
        return new FireTariffResponse(
                tariff.getClaveIncendio(),
                tariff.getTasaBase(),
                tariff.getDescripcion(),
                tariff.getUpdatedAt()
        );
    }
}
