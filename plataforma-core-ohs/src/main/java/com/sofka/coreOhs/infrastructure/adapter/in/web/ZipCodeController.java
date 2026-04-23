package com.sofka.coreOhs.infrastructure.adapter.in.web;

import com.sofka.coreOhs.domain.zipcode.model.ZipCode;
import com.sofka.coreOhs.domain.zipcode.port.in.CrearZipCodeUseCase;
import com.sofka.coreOhs.domain.zipcode.port.in.CrearZipCodeUseCase.CrearZipCodeCommand;
import com.sofka.coreOhs.domain.zipcode.port.in.ObtenerZipCodeUseCase;
import com.sofka.coreOhs.infrastructure.adapter.in.web.dto.ActualizarZipCodeRequest;
import com.sofka.coreOhs.infrastructure.adapter.in.web.dto.CrearZipCodeRequest;
import com.sofka.coreOhs.infrastructure.adapter.in.web.dto.ZipCodeResponse;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/v1/zip-codes")
@RequiredArgsConstructor
public class ZipCodeController {

    private final CrearZipCodeUseCase crearZipCodeUseCase;
    private final ObtenerZipCodeUseCase obtenerZipCodeUseCase;

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ZipCodeResponse> crear(@Valid @RequestBody CrearZipCodeRequest request) {
        log.info("POST /v1/zip-codes - cp: {}", request.codigoPostal());
        ZipCode zipCode = crearZipCodeUseCase.crear(new CrearZipCodeCommand(
                request.codigoPostal(),
                request.nivelZona(),
                request.colonia(),
                request.municipio(),
                request.estadoGeo()
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(zipCode));
    }

    @GetMapping("/{codigoPostal}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ZipCodeResponse> obtenerPorCodigo(@PathVariable String codigoPostal) {
        ZipCode zipCode = obtenerZipCodeUseCase.obtenerPorCodigoPostal(codigoPostal);
        return ResponseEntity.ok(toResponse(zipCode));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Page<ZipCodeResponse>> listar(
            @RequestParam(required = false) String nivel_zona,
            @PageableDefault(size = 20, page = 0) Pageable pageable) {
        Page<ZipCodeResponse> page = obtenerZipCodeUseCase
                .listarPorNivelZona(nivel_zona != null ? nivel_zona : "", pageable)
                .map(this::toResponse);
        return ResponseEntity.ok(page);
    }

    @PutMapping("/{codigoPostal}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ZipCodeResponse> actualizar(
            @PathVariable String codigoPostal,
            @Valid @RequestBody ActualizarZipCodeRequest request) {
        ZipCode zipCode = obtenerZipCodeUseCase.actualizar(
                codigoPostal,
                request.nivelZona(),
                request.colonia(),
                request.municipio(),
                request.estadoGeo()
        );
        return ResponseEntity.ok(toResponse(zipCode));
    }

    private ZipCodeResponse toResponse(ZipCode zipCode) {
        return new ZipCodeResponse(
                zipCode.getCodigoPostal(),
                zipCode.getNivelZona(),
                zipCode.getColonia(),
                zipCode.getMunicipio(),
                zipCode.getEstadoGeo(),
                zipCode.getUpdatedAt()
        );
    }
}
