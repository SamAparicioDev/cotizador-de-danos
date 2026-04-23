package com.sofka.coreOhs.infrastructure.adapter.in.web;

import com.sofka.coreOhs.domain.folio.port.out.FolioGeneratorPort;
import com.sofka.coreOhs.infrastructure.adapter.in.web.dto.FolioResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller para generación de folios únicos de cotización.
 * SPEC-002 — Gestión de Folio de Cotización.
 *
 * POST /v1/folios — requiere JWT Bearer (EJECUTIVO_CUENTA o ADMINISTRADOR).
 */
@Slf4j
@RestController
@RequestMapping("/v1/folios")
@RequiredArgsConstructor
public class FolioController {

    private final FolioGeneratorPort folioGeneratorPort;

    /**
     * Genera un nuevo folio único de cotización.
     * El folio tiene formato COT-XXXXXX (6 dígitos con padding de ceros).
     *
     * @return 201 Created con el número de folio generado
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('EJECUTIVO_CUENTA', 'ADMINISTRADOR')")
    public ResponseEntity<FolioResponse> generarFolio() {
        String numeroFolio = folioGeneratorPort.generarNuevoFolio();
        log.info("Folio generado: {}", numeroFolio);
        return ResponseEntity.status(HttpStatus.CREATED).body(new FolioResponse(numeroFolio));
    }
}
