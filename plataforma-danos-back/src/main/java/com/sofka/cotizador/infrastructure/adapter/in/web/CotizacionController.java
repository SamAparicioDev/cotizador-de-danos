package com.sofka.cotizador.infrastructure.adapter.in.web;

import com.sofka.cotizador.domain.model.Cobertura;
import com.sofka.cotizador.domain.model.Cotizacion;
import com.sofka.cotizador.domain.model.vo.Deducible;
import com.sofka.cotizador.domain.model.vo.FinanzasDoc;
import com.sofka.cotizador.domain.model.vo.SumaAsegurada;
import com.sofka.cotizador.domain.model.vo.TasaBase;
import com.sofka.cotizador.domain.model.vo.TipoIdentificacion;
import com.sofka.cotizador.domain.port.in.CalcularPrimaCommand;
import com.sofka.cotizador.domain.port.in.CalcularPrimaUseCase;
import com.sofka.cotizador.domain.port.in.CrearCotizacionCommand;
import com.sofka.cotizador.domain.port.in.CrearCotizacionUseCase;
import com.sofka.cotizador.domain.port.in.GestionCoberturasUseCase;
import com.sofka.cotizador.domain.port.in.GestionUbicacionesUseCase;
import com.sofka.cotizador.domain.port.in.GuardarDatosGeneralesCommand;
import com.sofka.cotizador.domain.port.in.GuardarDatosGeneralesUseCase;
import com.sofka.cotizador.domain.port.out.CatalogoCoberturaPort;
import com.sofka.cotizador.domain.port.out.CotizacionRepositoryPort;
import com.sofka.cotizador.infrastructure.adapter.in.web.dto.ActualizarUbicacionRequest;
import com.sofka.cotizador.infrastructure.adapter.in.web.dto.AgregarUbicacionRequest;
import com.sofka.cotizador.infrastructure.adapter.in.web.dto.CalcularPrimaRequest;
import com.sofka.cotizador.infrastructure.adapter.in.web.dto.CatalogoCoberturaResponse;
import com.sofka.cotizador.infrastructure.adapter.in.web.dto.CotizacionResponse;
import com.sofka.cotizador.infrastructure.adapter.in.web.dto.DatosGeneralesRequest;
import com.sofka.cotizador.infrastructure.adapter.in.web.dto.DatosGeneralesResponse;
import com.sofka.cotizador.infrastructure.adapter.in.web.dto.FinanzasResponse;
import com.sofka.cotizador.infrastructure.adapter.in.web.dto.GarantiaResponse;
import com.sofka.cotizador.infrastructure.adapter.in.web.dto.GuardarCoberturasRequest;
import com.sofka.cotizador.infrastructure.adapter.out.persistence.entity.DatosAseguradoDoc;
import com.sofka.cotizador.infrastructure.adapter.out.persistence.entity.VigenciaDoc;
import com.sofka.cotizador.infrastructure.exception.CotizacionNotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Controlador REST para operaciones sobre cotizaciones.
 * Responsabilidad: parsing HTTP, delegacion al caso de uso y construccion de respuesta.
 * Prohibido: logica de negocio en este componente.
 */
@RestController
@RequestMapping("/api/v1/cotizaciones")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Cotizaciones", description = "Gestion de cotizaciones de danos")
@SecurityRequirement(name = "BearerAuth")
public class CotizacionController {

    private final GuardarDatosGeneralesUseCase guardarDatosGeneralesUseCase;
    private final CrearCotizacionUseCase crearCotizacionUseCase;
    private final CalcularPrimaUseCase calcularPrimaUseCase;
    private final CotizacionRepositoryPort cotizacionRepositoryPort;
    private final GestionUbicacionesUseCase gestionUbicacionesUseCase;
    private final GestionCoberturasUseCase gestionCoberturasUseCase;
    private final CatalogoCoberturaPort catalogoCoberturaPort;

    /**
     * POST /api/v1/cotizaciones — Crea una nueva cotización en estado BORRADOR.
     * Requiere header Idempotency-Key con UUID v4. Idempotente: reintentos con la misma
     * clave retornan HTTP 200 con la respuesta original.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('EJECUTIVO_CUENTA', 'ADMINISTRADOR')")
    @Operation(summary = "Crear cotización", description = "Crea una cotización nueva en estado BORRADOR. Soporta idempotencia via header Idempotency-Key.")
    public ResponseEntity<CotizacionResponse> crear(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            Authentication auth) {

        log.info("POST /cotizaciones - usuario={}, idempotencyKey={}", auth.getName(), idempotencyKey);

        CrearCotizacionCommand command = new CrearCotizacionCommand(idempotencyKey, auth.getName());
        CrearCotizacionUseCase.CrearCotizacionResult result = crearCotizacionUseCase.crear(command);

        CotizacionResponse response = CotizacionResponse.fromDomain(result.cotizacion());
        HttpStatus status = result.esNueva() ? HttpStatus.CREATED : HttpStatus.OK;

        return ResponseEntity.status(status).body(response);
    }

    /**
     * GET /api/v1/cotizaciones — Lista cotizaciones del usuario autenticado con paginación.
     * Filtra opcionalmente por folio con el parámetro q.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('EJECUTIVO_CUENTA', 'ADMINISTRADOR')")
    @Operation(summary = "Listar cotizaciones", description = "Lista cotizaciones del usuario autenticado con paginación y filtro opcional.")
    public ResponseEntity<Page<CotizacionResponse>> listar(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication auth) {

        if (page < 0) {
            throw new IllegalArgumentException("El parámetro page debe ser >= 0");
        }
        if (size > 100) {
            throw new IllegalArgumentException("El parámetro size no puede ser mayor a 100");
        }

        log.debug("GET /cotizaciones - usuario={}, q={}, page={}, size={}", auth.getName(), q, page, size);

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("updatedAt").descending());

        // ADMINISTRADOR ve todas las cotizaciones; EJECUTIVO_CUENTA solo las propias
        boolean esAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMINISTRADOR"));

        Page<CotizacionResponse> result = esAdmin
                ? cotizacionRepositoryPort.findAll(q, pageRequest).map(CotizacionResponse::fromDomain)
                : cotizacionRepositoryPort.findByUsuario(auth.getName(), q, pageRequest).map(CotizacionResponse::fromDomain);

        return ResponseEntity.ok(result);
    }

    /**
     * GET /api/v1/cotizaciones/{numeroFolio} — Obtiene una cotización por su folio.
     * Retorna 404 si el folio no existe.
     */
    @GetMapping("/{numeroFolio}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Obtener cotización por folio")
    public ResponseEntity<CotizacionResponse> obtener(@PathVariable String numeroFolio) {
        log.debug("GET /cotizaciones/{}", numeroFolio);

        Cotizacion cotizacion = cotizacionRepositoryPort.findByNumeroFolio(numeroFolio)
                .orElseThrow(() -> new CotizacionNotFoundException(numeroFolio));

        return ResponseEntity.ok(CotizacionResponse.fromDomain(cotizacion));
    }

    @PatchMapping("/{numeroFolio}/datos-generales")
    @PreAuthorize("hasAnyRole('EJECUTIVO_CUENTA', 'ADMINISTRADOR')")
    @Operation(summary = "Guardar datos generales del asegurado",
               description = "Actualiza nombre, identificacion, domicilio, agente y vigencia de la cotizacion. " +
                             "Transiciona de BORRADOR a EN_PROCESO.")
    public ResponseEntity<DatosGeneralesResponse> guardarDatosGenerales(
            @PathVariable String numeroFolio,
            @Valid @RequestBody DatosGeneralesRequest request,
            Authentication auth) {

        log.info("PATCH datos-generales - folio={}, usuario={}", numeroFolio, auth.getName());

        TipoIdentificacion tipoId;
        try {
            tipoId = TipoIdentificacion.valueOf(request.tipoIdentificacion().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Tipo de identificacion invalido: " + request.tipoIdentificacion() +
                    ". Valores aceptados: CEDULA, NIT");
        }

        GuardarDatosGeneralesCommand command = new GuardarDatosGeneralesCommand(
                numeroFolio,
                request.nombreAsegurado(),
                tipoId,
                request.numeroIdentificacion(),
                request.domicilio(),
                request.agenteId(),
                request.fechaInicio(),
                request.fechaFin(),
                request.version(),
                auth.getName()
        );

        Cotizacion cotizacion = guardarDatosGeneralesUseCase.ejecutar(command);

        DatosGeneralesResponse response = toResponse(cotizacion);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{numeroFolio}/ubicaciones")
    @PreAuthorize("hasRole('EJECUTIVO_CUENTA')")
    public ResponseEntity<CotizacionResponse> agregarUbicacion(
            @PathVariable String numeroFolio,
            @Valid @RequestBody AgregarUbicacionRequest request,
            Authentication auth) {
        Cotizacion cotizacion = gestionUbicacionesUseCase.agregarUbicacion(
                new GestionUbicacionesUseCase.AgregarUbicacionCommand(
                        numeroFolio, request.descripcionUbicacion(),
                        request.codigoPostal(), request.giroClave(), request.giroNombre()));
        return ResponseEntity.status(HttpStatus.CREATED).body(CotizacionResponse.fromDomain(cotizacion));
    }

    @GetMapping("/{numeroFolio}/ubicaciones")
    @PreAuthorize("hasRole('EJECUTIVO_CUENTA')")
    public ResponseEntity<CotizacionResponse> listarUbicaciones(@PathVariable String numeroFolio) {
        Cotizacion cotizacion = gestionUbicacionesUseCase.listarUbicaciones(numeroFolio);
        return ResponseEntity.ok(CotizacionResponse.fromDomain(cotizacion));
    }

    @PatchMapping("/{numeroFolio}/ubicaciones/{ubicacionId}")
    @PreAuthorize("hasRole('EJECUTIVO_CUENTA')")
    public ResponseEntity<CotizacionResponse> actualizarUbicacion(
            @PathVariable String numeroFolio,
            @PathVariable String ubicacionId,
            @Valid @RequestBody ActualizarUbicacionRequest request,
            Authentication auth) {
        Cotizacion cotizacion = gestionUbicacionesUseCase.actualizarUbicacion(
                new GestionUbicacionesUseCase.ActualizarUbicacionCommand(
                        numeroFolio, ubicacionId, request.descripcionUbicacion(),
                        request.codigoPostal(), request.giroClave(), request.giroNombre(), request.version()));
        return ResponseEntity.ok(CotizacionResponse.fromDomain(cotizacion));
    }

    @DeleteMapping("/{numeroFolio}/ubicaciones/{ubicacionId}")
    @PreAuthorize("hasRole('EJECUTIVO_CUENTA')")
    public ResponseEntity<Void> eliminarUbicacion(
            @PathVariable String numeroFolio,
            @PathVariable String ubicacionId,
            @RequestParam(required = false) Integer version,
            Authentication auth) {
        gestionUbicacionesUseCase.eliminarUbicacion(
                new GestionUbicacionesUseCase.EliminarUbicacionCommand(numeroFolio, ubicacionId, version));
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{numeroFolio}/ubicaciones/{ubicacionId}/coberturas")
    @PreAuthorize("hasRole('EJECUTIVO_CUENTA')")
    public ResponseEntity<CotizacionResponse> guardarCoberturas(
            @PathVariable String numeroFolio,
            @PathVariable String ubicacionId,
            @Valid @RequestBody GuardarCoberturasRequest request,
            Authentication auth) {

        List<Cobertura> coberturas = request.coberturas().stream()
                .map(c -> new Cobertura(
                        c.coberturaId(), c.nombre(),
                        new SumaAsegurada(c.sumaAsegurada()),
                        new Deducible(c.deducible().tipo(), c.deducible().valor()),
                        c.tasaBase() != null ? new TasaBase(c.tasaBase()) : null,
                        c.garantias() != null ? c.garantias() : List.of()))
                .toList();

        GestionCoberturasUseCase.GuardarCoberturasCommand command =
                new GestionCoberturasUseCase.GuardarCoberturasCommand(
                        numeroFolio, ubicacionId, coberturas, request.version(), auth.getName());

        Cotizacion cotizacion = gestionCoberturasUseCase.guardarCoberturas(command);
        return ResponseEntity.ok(CotizacionResponse.fromDomain(cotizacion));
    }

    @GetMapping("/{numeroFolio}/coberturas-catalogo")
    @PreAuthorize("hasRole('EJECUTIVO_CUENTA')")
    public ResponseEntity<List<CatalogoCoberturaResponse>> obtenerCatalogo(
            @PathVariable String numeroFolio,
            Authentication auth) {

        List<CatalogoCoberturaPort.CoberturaDefinicion> definiciones = catalogoCoberturaPort.obtenerCatalogo();
        List<CatalogoCoberturaResponse> response = definiciones.stream()
                .map(d -> new CatalogoCoberturaResponse(
                        d.coberturaId(), d.nombre(), d.obligatoria(),
                        d.garantias().stream()
                                .map(g -> new GarantiaResponse(g.garantiaId(), g.nombre()))
                                .toList()))
                .toList();
        return ResponseEntity.ok(response);
    }

    private DatosGeneralesResponse toResponse(Cotizacion cotizacion) {
        DatosAseguradoDoc datosDoc = null;
        if (cotizacion.getDatosAsegurado() != null) {
            var d = cotizacion.getDatosAsegurado();
            datosDoc = new DatosAseguradoDoc(
                    d.nombreAsegurado(),
                    d.tipoIdentificacion().name(),
                    d.numeroIdentificacion(),
                    d.domicilio()
            );
        }

        VigenciaDoc vigenciaDoc = null;
        if (cotizacion.getVigenciaInicio() != null && cotizacion.getVigenciaFin() != null) {
            int dias = (int) ChronoUnit.DAYS.between(
                    cotizacion.getVigenciaInicio(), cotizacion.getVigenciaFin());
            vigenciaDoc = new VigenciaDoc(
                    cotizacion.getVigenciaInicio(),
                    cotizacion.getVigenciaFin(),
                    dias
            );
        }

        return new DatosGeneralesResponse(
                cotizacion.getNumeroFolio(),
                cotizacion.getEstadoCotizacion(),
                cotizacion.getVersion(),
                datosDoc,
                cotizacion.getAgenteId() != null ? cotizacion.getAgenteId().toString() : null,
                vigenciaDoc,
                cotizacion.getUsuarioModifico(),
                cotizacion.getCreatedAt(),
                cotizacion.getUpdatedAt()
        );
    }

    /**
     * POST /api/v1/cotizaciones/{numeroFolio}/calcular — Calcula prima neta y comercial.
     * Transición atómica EN_PROCESO → CALCULADA.
     * Requiere version en body para optimistic locking.
     */
    @PostMapping("/{numeroFolio}/calcular")
    @PreAuthorize("hasAnyRole('EJECUTIVO_CUENTA', 'ADMINISTRADOR')")
    @Operation(summary = "Calcular prima neta y comercial",
               description = "Calcula la prima neta y comercial de una cotización. " +
                             "Requiere estado EN_PROCESO. Transiciona a CALCULADA.")
    public ResponseEntity<FinanzasResponse> calcularPrima(
            @PathVariable String numeroFolio,
            @Valid @RequestBody CalcularPrimaRequest request) {

        log.info("POST /cotizaciones/{}/calcular - version={}", numeroFolio, request.version());

        CalcularPrimaCommand command = new CalcularPrimaCommand(numeroFolio, request.version());
        FinanzasDoc finanzas = calcularPrimaUseCase.calcular(command);

        return ResponseEntity.ok(FinanzasResponse.fromDomain(finanzas));
    }

    /**
     * GET /api/v1/cotizaciones/{numeroFolio}/finanzas — Obtiene desglose financiero.
     * Solo disponible si la cotización está en estado CALCULADA.
     */
    @GetMapping("/{numeroFolio}/finanzas")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Obtener desglose financiero",
               description = "Retorna el desglose de prima neta y comercial de una cotización ya calculada.")
    public ResponseEntity<FinanzasResponse> obtenerFinanzas(@PathVariable String numeroFolio) {
        log.debug("GET /cotizaciones/{}/finanzas", numeroFolio);

        Cotizacion cotizacion = cotizacionRepositoryPort.findByNumeroFolio(numeroFolio)
                .orElseThrow(() -> new CotizacionNotFoundException(numeroFolio));

        if (cotizacion.getFinanzas() == null) {
            throw new IllegalStateException(
                    "La cotización no ha sido calculada aún. Use POST /cotizaciones/" +
                    numeroFolio + "/calcular");
        }

        return ResponseEntity.ok(FinanzasResponse.fromDomain(cotizacion.getFinanzas()));
    }
}
