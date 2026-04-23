package com.sofka.coreOhs.infrastructure.adapter.in.web;

import com.sofka.coreOhs.infrastructure.adapter.in.web.dto.CoverageResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controlador REST para el catálogo de coberturas disponibles.
 * SPEC-005: Selección de Coberturas y Garantías por Ubicación.
 * GET /v1/coverages — catálogo con datos hardcodeados (seed estático).
 */
@Slf4j
@RestController
@RequestMapping("/v1/coverages")
public class CoverageController {

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<CoverageResponse>> listar() {
        log.debug("GET /v1/coverages - catálogo de coberturas");
        return ResponseEntity.ok(catalogoEstatico());
    }

    /**
     * Catálogo estático de coberturas para seed.
     * En producción este dato vendría de tabla coverages en BD.
     */
    private List<CoverageResponse> catalogoEstatico() {
        return List.of(
                new CoverageResponse(
                        "cob-incendio",
                        "Incendio",
                        "Cobertura por daños por incendio accidental",
                        true,
                        List.of(new CoverageResponse.GarantiaResponse("gar-principal", "Principal"))
                ),
                new CoverageResponse(
                        "cob-equipo-electronico",
                        "Equipo Electrónico",
                        "Cobertura por daños a equipos electrónicos",
                        false,
                        List.of(
                                new CoverageResponse.GarantiaResponse("gar-portatiles", "Portátiles"),
                                new CoverageResponse.GarantiaResponse("gar-tablets", "Tablets"),
                                new CoverageResponse.GarantiaResponse("gar-camaras", "Cámaras"),
                                new CoverageResponse.GarantiaResponse("gar-perifericos", "Otros periféricos")
                        )
                ),
                new CoverageResponse(
                        "cob-rc",
                        "Responsabilidad Civil",
                        "Cobertura por responsabilidad civil hacia terceros",
                        false,
                        List.of()
                ),
                new CoverageResponse(
                        "cob-robo",
                        "Robo",
                        "Cobertura por robo con violencia",
                        false,
                        List.of()
                )
        );
    }
}
