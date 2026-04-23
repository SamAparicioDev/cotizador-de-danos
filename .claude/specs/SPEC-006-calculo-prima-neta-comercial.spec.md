---
id: SPEC-006
status: IMPLEMENTED
feature: calculo-prima-neta-comercial
created: 2026-04-19
updated: 2026-04-21
author: spec-generator
version: "2.0"
related-specs:
  - SPEC-002
  - SPEC-004
  - SPEC-005
  - SPEC-007
  - SPEC-008
---

# SPEC-006 — Cálculo de Prima Neta y Comercial

## 1. REQUERIMIENTOS

### Historias de Usuario

#### HU-06-001: Calcular prima neta por ubicación
Como ejecutivo de cuenta, quiero que el sistema calcule automáticamente la prima neta para cada ubicación basada en la suma de coberturas, tasa base de incendio y factores de zona (TEV, FHM), para tener un desglose financiero preciso y validado.

**Criterios de Aceptación (Gherkin):**
```gherkin
Escenario: Cálculo exitoso de prima neta con múltiples coberturas
  Dado que una cotización tiene 2 ubicaciones con 3 coberturas cada una
  Y cada cobertura tiene suma asegurada y tasa base de incendio
  Y la ubicación tiene un nivel_zona que existe en plataforma-core-ohs
  Cuando se invoca POST /api/v1/cotizaciones/{folio}/calcular con version válido
  Entonces prima_neta_ubicacion = Σ(tasa_base × suma_asegurada) × factor_tev × factor_fhm
  Y se retorna HTTP 200 con finanzas en respuesta

Escenario: Error por versión desactualizada (optimistic locking)
  Dado una cotización con version = 2 en BD
  Cuando se envía POST /api/v1/cotizaciones/{folio}/calcular con version = 1
  Entonces se retorna HTTP 409 Conflict con detalle "documento fue modificado por otro usuario"
  Y la cotización NO cambia de estado

Escenario: Error por ubicación sin nivel_zona válido
  Dado una ubicación con nivel_zona que NO existe en plataforma-core-ohs
  Cuando se invoca POST /api/v1/cotizaciones/{folio}/calcular
  Entonces se retorna HTTP 422 con detalle "nivel_zona no encontrado en catálogo de zonas"
  Y la cotización permanece en estado EN_PROCESO

Escenario: Cobertura con suma asegurada = 0
  Dado una cobertura con suma_asegurada = 0
  Cuando se invoca POST /api/v1/cotizaciones/{folio}/calcular
  Entonces esa cobertura contribuye 0 a suma_coberturas
  Y el cálculo continúa con las otras coberturas

Escenario: Recuperación de finanzas ya calculadas
  Dado una cotización en estado CALCULADA
  Cuando se invoca GET /api/v1/cotizaciones/{folio}/finanzas
  Entonces se retorna HTTP 200 con sección finanzas (prima_neta_total, prima_comercial_total, desglose_ubicaciones[], fecha_calculo)
```

#### HU-06-002: Aplicar recargo comercial a prima neta
Como jefe de área financiera, quiero que se aplique automáticamente un recargo comercial (factor 1.25 por defecto, configurable) a la prima neta para obtener la prima comercial que el cliente pagará, manteniendo un desglose auditabl.

**Criterios de Aceptación (Gherkin):**
```gherkin
Escenario: Recargo comercial por defecto
  Dado que recargo_comercial = 1.25 en application.yml
  Y prima_neta_total = 1000.00
  Cuando se calcula prima_comercial
  Entonces prima_comercial_total = 1000.00 × 1.25 = 1250.00
  Y se almacena en finanzas.prima_comercial_total

Escenario: Recargo comercial personalizado
  Dado que recargo_comercial = 1.30 en application.yml
  Y prima_neta_total = 1000.00
  Cuando se calcula prima_comercial
  Entonces prima_comercial_total = 1000.00 × 1.30 = 1300.00

Escenario: Recargo comercial NO se envía desde request
  Dado que el cliente intenta enviar recargo_comercial en el body
  Cuando se procesa POST /api/v1/cotizaciones/{folio}/calcular
  Entonces recargo_comercial es ignorado completamente
  Y se usa SIEMPRE el valor de application.yml

Escenario: Ausencia de prima_neta (cotización vacía)
  Dado una cotización con 0 ubicaciones o 0 coberturas
  Cuando se invoca POST /api/v1/cotizaciones/{folio}/calcular
  Entonces prima_neta_total = 0 y prima_comercial_total = 0
  Y se almacena finanzas con ambos valores en cero
```

#### HU-06-003: Transición atómica de estado a CALCULADA
Como DBA, quiero que la transición EN_PROCESO → CALCULADA y la actualización de finanzas sean atómicas, para evitar estados inconsistentes si falla el cálculo a mitad del proceso.

**Criterios de Aceptación (Gherkin):**
```gherkin
Escenario: Transición exitosa a CALCULADA
  Dado una cotización en estado EN_PROCESO
  Cuando POST /api/v1/cotizaciones/{folio}/calcular completa exitosamente
  Entonces estado_cotizacion = CALCULADA
  Y finanzas se actualiza con todos los campos (prima_neta_total, prima_comercial_total, desglose_ubicaciones[], fecha_calculo)
  Y ambas operaciones ocurren en una sola transacción SQL
  Y version se incrementa

Escenario: Fallo en validación aborta transacción
  Dado una validación pre-cálculo (ej. zona_factor no existe)
  Cuando POST /api/v1/cotizaciones/{folio}/calcular falla en validación
  Entonces estado_cotizacion permanece EN_PROCESO
  Y finanzas NO se actualiza
  Y version NO se incrementa

Escenario: Idempotencia en reintentos
  Dado una cotización que ya está CALCULADA
  Cuando se invoca POST /api/v1/cotizaciones/{folio}/calcular de nuevo
  Entonces se retorna HTTP 422 "Cotización ya ha sido calculada"
  Y no se vuelve a calcular
```

#### HU-06-004: Deduplicación de factores de zona
Como arquitecto, quiero que el servicio deduque las zonas únicas de todas las ubicaciones, las busque UNA sola vez en plataforma-core-ohs (en paralelo o secuencialmente), y las cachee en memoria durante la transacción, para optimizar el rendimiento.

**Criterios de Aceptación (Gherkin):**
```gherkin
Escenario: Deduplicación de zonas
  Dado una cotización con 5 ubicaciones distribuidas en 3 zonas diferentes
  Cuando se invoca POST /api/v1/cotizaciones/{folio}/calcular
  Entonces se realizan EXACTAMENTE 3 llamadas GET a plataforma-core-ohs (una por zona única)
  Y no se hizo una llamada por ubicación (5 llamadas no deseadas)
  Y los factores se cachean en Map<String, ZoneFactor> dentro del servicio

Escenario: Caché en memoria durante cálculo
  Dado 5 ubicaciones con la misma zona
  Cuando se invoca POST /api/v1/cotizaciones/{folio}/calcular
  Entonces se realiza 1 ÚNICA llamada GET a plataforma-core-ohs
  Y los 4 accesos siguientes usan el caché local
  Y NO hay Redis

Escenario: Error en obtención de factor borra caché y retorna error
  Dado una zona que deja de existir en plataforma-core-ohs entre ubicaciones
  Cuando se intenta obtener el factor de zona
  Entonces se retorna HTTP 422 "Zone factor no encontrado"
  Y el caché local se descarta
```

#### HU-06-005: Endpoint para consultar finanzas calculadas
Como frontend, quiero poder consultar la sección de finanzas de una cotización ya calculada sin disparar un nuevo cálculo, para mostrar el resumen en pantalla.

**Criterios de Aceptación (Gherkin):**
```gherkin
Escenario: Obtener finanzas de cotización CALCULADA
  Dado una cotización en estado CALCULADA con finanzas ya almacenadas
  Cuando se invoca GET /api/v1/cotizaciones/{folio}/finanzas
  Entonces se retorna HTTP 200 con objeto FinanzasResponse:
    {
      "prima_neta_total": 1000.00,
      "prima_comercial_total": 1250.00,
      "recargo_comercial": 1.25,
      "desglose_ubicaciones": [
        {
          "codigo_postal": "280015",
          "prima_neta": 300.00,
          "coberturas": [
            { "clave_incendio": "REST01", "tasa_base": 0.025, "suma_asegurada": 10000.00, "prima": 250.00 }
          ]
        }
      ],
      "fecha_calculo": "2026-04-20T14:30:00Z"
    }

Escenario: GET finanzas en cotización sin calcular
  Dado una cotización en estado BORRADOR o EN_PROCESO sin finanzas
  Cuando se invoca GET /api/v1/cotizaciones/{folio}/finanzas
  Entonces se retorna HTTP 422 "Cotización no ha sido calculada aún"
```

### Reglas de Negocio

1. **Fórmula de cálculo (invariante de dominio)**
   ```
   suma_coberturas = Σ(tasa_base × suma_asegurada) para cada cobertura en ubicación
   prima_neta_ubicacion = suma_coberturas × factor_tev × factor_fhm
   prima_neta_total = Σ(prima_neta_ubicacion) para todas las ubicaciones
   prima_comercial_total = prima_neta_total × recargo_comercial
   ```

2. **Recargo comercial es configuración, no parámetro**
   - Valor por defecto: 1.25
   - Propiedad: `calculo.recargo-comercial` en `application.yml`
   - NUNCA debe enviarse en el request ni leerse desde BD

3. **Optimistic locking obligatorio**
   - El cliente DEBE enviar `version` en el body
   - Si `version` no coincide con BD, lanzar `OptimisticLockingFailureException` → HTTP 409
   - Evita race conditions entre múltiples usuarios

4. **Validación pre-cálculo (en cascada)**
   - ✅ Cotización en estado EN_PROCESO
   - ✅ Al menos 1 ubicación válida
   - ✅ Cada ubicación tiene al menos 1 cobertura
   - ✅ Cada cobertura tiene suma_asegurada > 0
   - ✅ Cada ubicación tiene nivel_zona válido en plataforma-core-ohs
   - ✅ Cada nivel_zona tiene factores TEV y FHM válidos en plataforma-core-ohs

5. **Atomicidad de transacción**
   - Actualización de `estado_cotizacion` → CALCULADA
   - Actualización de `finanzas` JSONB
   - Incremento de `version`
   - Todo en una transacción SQL única

6. **Caché de factores de zona**
   - Deduplicar `nivel_zona` de todas las ubicaciones
   - Fetch paralelo/secuencial a plataforma-core-ohs (SIN Redis)
   - Map<String, ZoneFactor> en memoria durante el servicio
   - Descartar después de transacción completada

---

## 2. DISEÑO

### Modelos de Dominio

#### Aggregado Cotizacion (actualización)
```java
// domain/model/Cotizacion.java — solo cambios relevantes
public class Cotizacion {
    private UUID id;
    private String numeroFolio;
    private EstadoCotizacion estadoCotizacion;  // BORRADOR, EN_PROCESO, CALCULADA
    private int version;  // @Version de JPA para optimistic locking
    private List<UbicacionDoc> ubicaciones;     // JSONB
    private List<CoberturaDoc> coberturasLocales; // JSONB
    private FinanzasDoc finanzas;                // JSONB — NUEVA
    private Instant createdAt;
    private Instant updatedAt;

    // Métodos de dominio
    public void validarParaCalculo() throws CotizacionInvalidaException {
        if (estadoCotizacion != EstadoCotizacion.EN_PROCESO)
            throw new CotizacionInvalidaException("Estado debe ser EN_PROCESO");
        if (ubicaciones.isEmpty())
            throw new CotizacionInvalidaException("Debe tener al menos 1 ubicación");
        if (ubicaciones.stream().anyMatch(u -> u.coberturas().isEmpty()))
            throw new CotizacionInvalidaException("Todas las ubicaciones deben tener coberturas");
        // ... más validaciones
    }

    public void marcarComoCalculada(FinanzasDoc finanzas) {
        this.estadoCotizacion = EstadoCotizacion.CALCULADA;
        this.finanzas = finanzas;
        this.updatedAt = Instant.now();
    }
}
```

#### Value Object: FinanzasDoc
```java
// domain/model/vo/FinanzasDoc.java — nueva clase de dominio
public record FinanzasDoc(
    BigDecimal primaNetaTotal,
    BigDecimal primaComercialTotal,
    BigDecimal recargoComercial,
    List<DesgloseUbicacionDoc> desgloseUbicaciones,
    Instant fechaCalculo
) {
    public FinanzasDoc {
        Objects.requireNonNull(primaNetaTotal, "primaNetaTotal no puede ser nulo");
        Objects.requireNonNull(primaComercialTotal, "primaComercialTotal no puede ser nulo");
        Objects.requireNonNull(desgloseUbicaciones, "desgloseUbicaciones no puede ser nulo");
        Objects.requireNonNull(fechaCalculo, "fechaCalculo no puede ser nulo");
    }

    public static FinanzasDoc crear(
            BigDecimal primaNetaTotal,
            BigDecimal recargoComercial,
            List<DesgloseUbicacionDoc> desgloseUbicaciones) {
        return new FinanzasDoc(
            primaNetaTotal,
            primaNetaTotal.multiply(recargoComercial),
            recargoComercial,
            desgloseUbicaciones,
            Instant.now()
        );
    }
}

public record DesgloseUbicacionDoc(
    String codigoPostal,
    BigDecimal primaNeta,
    List<DesgloseCoberturDoc> coberturas
) {}

public record DesgloseCoberturDoc(
    String claveIncendio,
    BigDecimal tasaBase,
    BigDecimal sumaAsegurada,
    BigDecimal prima
) {}
```

#### Value Object: ZoneFactor (del puerto de salida)
```java
// domain/model/vo/ZoneFactor.java
public record ZoneFactor(
    String nivelZona,
    BigDecimal factorTEV,
    BigDecimal factorFHM
) {
    public ZoneFactor {
        Objects.requireNonNull(nivelZona, "nivelZona no puede ser nulo");
        Objects.requireNonNull(factorTEV, "factorTEV no puede ser nulo");
        Objects.requireNonNull(factorFHM, "factorFHM no puede ser nulo");
    }
}
```

### Puertos

#### Input Port: CalcularPrimaUseCase
```java
// domain/port/in/CalcularPrimaUseCase.java
public interface CalcularPrimaUseCase {
    FinanzasResponse calcular(CalcularPrimaCommand command) throws CotizacionInvalidaException;
}

public record CalcularPrimaCommand(
    String numeroFolio,
    int version
) {}
```

#### Output Port: ZoneFactorLookupPort
```java
// domain/port/out/ZoneFactorLookupPort.java
public interface ZoneFactorLookupPort {
    /**
     * Obtiene los factores de zona (TEV, FHM) para un nivel_zona específico.
     * @param nivelZona código de zona desde plataforma-core-ohs
     * @return ZoneFactor con factores válidos
     * @throws ZoneFactorNoEncontradoException si no existe
     */
    ZoneFactor obtenerFactores(String nivelZona) throws ZoneFactorNoEncontradoException;
}
```

### Domain Service

#### CalculoPrimaService
```java
// domain/service/CalculoPrimaService.java
@Slf4j
public class CalculoPrimaService implements CalcularPrimaUseCase {

    private final CotizacionRepositoryPort cotizacionRepo;
    private final ZoneFactorLookupPort zoneFactorPort;
    private final BigDecimal recargoComercial;

    public CalculoPrimaService(
            CotizacionRepositoryPort cotizacionRepo,
            ZoneFactorLookupPort zoneFactorPort,
            @Value("${calculo.recargo-comercial:1.25}") BigDecimal recargoComercial) {
        this.cotizacionRepo = cotizacionRepo;
        this.zoneFactorPort = zoneFactorPort;
        this.recargoComercial = recargoComercial;
    }

    @Override
    public FinanzasResponse calcular(CalcularPrimaCommand command) throws CotizacionInvalidaException {
        // 1. Obtener cotización
        var cotizacion = cotizacionRepo.findByFolio(command.numeroFolio())
            .orElseThrow(() -> new CotizacionNoEncontradaException(command.numeroFolio()));

        // 2. Validar versión (optimistic locking)
        if (cotizacion.getVersion() != command.version()) {
            throw new OptimisticLockingFailureException("Versión desactualizada");
        }

        // 3. Validar estado y contenido pre-cálculo
        cotizacion.validarParaCalculo();

        // 4. Deduplicar nivel_zonas de todas las ubicaciones
        Set<String> nivelesZonaUnicos = cotizacion.getUbicaciones().stream()
            .map(UbicacionDoc::nivelZona)
            .collect(Collectors.toSet());

        // 5. Buscar factores (deduplicados, en caché local)
        Map<String, ZoneFactor> zoneFactorCache = new HashMap<>();
        for (String nivel : nivelesZonaUnicos) {
            zoneFactorCache.put(nivel, zoneFactorPort.obtenerFactores(nivel));
        }

        // 6. Calcular prima por ubicación
        List<DesgloseUbicacionDoc> desglose = new ArrayList<>();
        BigDecimal primaNetaTotal = BigDecimal.ZERO;

        for (UbicacionDoc ubicacion : cotizacion.getUbicaciones()) {
            ZoneFactor factors = zoneFactorCache.get(ubicacion.nivelZona());

            // Suma de coberturas × factores
            BigDecimal sumaCoberturas = ubicacion.coberturas().stream()
                .map(cob -> cob.tasaBase()
                    .multiply(cob.sumaAsegurada()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal primaNetaUbicacion = sumaCoberturas
                .multiply(factors.factorTEV())
                .multiply(factors.factorFHM());

            primaNetaTotal = primaNetaTotal.add(primaNetaUbicacion);

            // Desglose por cobertura
            List<DesgloseCoberturDoc> desgloseCobertur = ubicacion.coberturas().stream()
                .map(cob -> new DesgloseCoberturDoc(
                    cob.claveIncendio(),
                    cob.tasaBase(),
                    cob.sumaAsegurada(),
                    cob.tasaBase().multiply(cob.sumaAsegurada())
                        .multiply(factors.factorTEV())
                        .multiply(factors.factorFHM())))
                .toList();

            desglose.add(new DesgloseUbicacionDoc(
                ubicacion.codigoPostal(),
                primaNetaUbicacion,
                desgloseCobertur));
        }

        // 7. Crear finanzas y marcar CALCULADA
        FinanzasDoc finanzas = FinanzasDoc.crear(primaNetaTotal, recargoComercial, desglose);
        cotizacion.marcarComoCalculada(finanzas);

        // 8. Guardar (transacción atómica)
        cotizacionRepo.save(cotizacion);

        // 9. Retornar respuesta
        return mapToResponse(finanzas);
    }

    private FinanzasResponse mapToResponse(FinanzasDoc finanzas) {
        // Mapper hacia DTO de respuesta
        // ...
        return new FinanzasResponse(
            finanzas.primaNetaTotal(),
            finanzas.primaComercialTotal(),
            finanzas.recargoComercial(),
            finanzas.desgloseUbicaciones().stream()
                .map(d -> new DesgloseUbicacionResponse(
                    d.codigoPostal(),
                    d.primaNeta(),
                    d.coberturas().stream()
                        .map(c -> new DesgloseCoberturResponse(
                            c.claveIncendio(),
                            c.tasaBase(),
                            c.sumaAsegurada(),
                            c.prima()))
                        .toList()))
                .toList(),
            finanzas.fechaCalculo());
    }
}
```

### Persistencia (JPA)

#### Entity: CotizacionEntity (actualización)
```java
// infrastructure/adapter/out/persistence/entity/CotizacionEntity.java
@Entity
@Table(name = "cotizaciones")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CotizacionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "numero_folio", unique = true, nullable = false)
    private String numeroFolio;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_cotizacion", nullable = false)
    private EstadoCotizacion estadoCotizacion;

    @Version
    private Integer version;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agente_id")
    private AgentEntity agente;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "ubicaciones", columnDefinition = "jsonb")
    private List<UbicacionDoc> ubicaciones = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "coberturas_por_ubicacion", columnDefinition = "jsonb")
    private List<CoberturaDoc> coberturasLocales = new ArrayList<>();

    // NUEVA columna para finanzas
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "finanzas", columnDefinition = "jsonb")
    private FinanzasDoc finanzas;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;
}
```

#### Migration Flyway
```sql
-- db/migration/V7__add_finanzas_to_cotizaciones.sql
ALTER TABLE cotizaciones
ADD COLUMN finanzas JSONB DEFAULT NULL;

COMMENT ON COLUMN cotizaciones.finanzas IS 'Desglose financiero: prima_neta_total, prima_comercial_total, recargo_comercial, desglose_ubicaciones[], fecha_calculo';
```

### API REST (Adaptador de entrada)

#### Controller: CotizacionController
```java
// infrastructure/adapter/in/web/CotizacionController.java
@RestController
@RequestMapping("/api/v1/cotizaciones")
@Slf4j
public class CotizacionController {

    private final CalcularPrimaUseCase calcularPrimaUseCase;
    private final CotizacionMapper cotizacionMapper;

    @PostMapping("/{folio}/calcular")
    @PreAuthorize("hasRole('EJECUTIVO_CUENTA')")
    public ResponseEntity<FinanzasResponse> calcularPrima(
            @PathVariable String folio,
            @Valid @RequestBody CalcularPrimaRequest request) {

        var command = new CalcularPrimaCommand(folio, request.version());
        var finanzas = calcularPrimaUseCase.calcular(command);

        return ResponseEntity.ok(finanzas);
    }

    @GetMapping("/{folio}/finanzas")
    @PreAuthorize("hasRole('EJECUTIVO_CUENTA')")
    public ResponseEntity<FinanzasResponse> obtenerFinanzas(@PathVariable String folio) {
        // Obtener cotización, validar CALCULADA, retornar finanzas
        // ...
        return ResponseEntity.ok(finanzasResponse);
    }
}
```

#### DTO: Request/Response
```java
// infrastructure/adapter/in/web/dto/CalcularPrimaRequest.java
public record CalcularPrimaRequest(
    @NotNull(message = "version es requerida")
    Integer version
) {}

// infrastructure/adapter/in/web/dto/FinanzasResponse.java
public record FinanzasResponse(
    BigDecimal primaNetaTotal,
    BigDecimal primaComercialTotal,
    BigDecimal recargoComercial,
    List<DesgloseUbicacionResponse> desgloseUbicaciones,
    Instant fechaCalculo
) {}

public record DesgloseUbicacionResponse(
    String codigoPostal,
    BigDecimal primaNeta,
    List<DesgloseCoberturResponse> coberturas
) {}

public record DesgloseCoberturResponse(
    String claveIncendio,
    BigDecimal tasaBase,
    BigDecimal sumaAsegurada,
    BigDecimal prima
) {}
```

### Adaptador: Lookup de Factores de Zona

#### HTTP Adapter (implementa ZoneFactorLookupPort)
```java
// infrastructure/adapter/out/client/CoreOhsZoneFactorAdapter.java
@Component
@Slf4j
public class CoreOhsZoneFactorAdapter implements ZoneFactorLookupPort {

    private final RestTemplate restTemplate;
    private final String coreOhsBaseUrl;

    public CoreOhsZoneFactorAdapter(RestTemplate restTemplate,
            @Value("${plataforma-core-ohs.url:http://localhost:8081}") String coreOhsBaseUrl) {
        this.restTemplate = restTemplate;
        this.coreOhsBaseUrl = coreOhsBaseUrl;
    }

    @Override
    public ZoneFactor obtenerFactores(String nivelZona) throws ZoneFactorNoEncontradoException {
        try {
            String url = coreOhsBaseUrl + "/v1/zone-factors/" + nivelZona;
            var response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                new HttpEntity<>(httpHeaders()),
                ZoneFactorResponse.class
            );

            if (response.getStatusCode() != HttpStatus.OK || response.getBody() == null) {
                throw new ZoneFactorNoEncontradoException("No encontrado: " + nivelZona);
            }

            var body = response.getBody();
            return new ZoneFactor(body.nivelZona(), body.factorTev(), body.factorFhm());

        } catch (RestClientException e) {
            log.error("Error al obtener factor de zona {}: {}", nivelZona, e.getMessage());
            throw new ZoneFactorNoEncontradoException("Servicio no disponible", e);
        }
    }

    private HttpHeaders httpHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Service-Token", System.getenv("SERVICE_TOKEN"));
        return headers;
    }

    record ZoneFactorResponse(String nivelZona, BigDecimal factorTev, BigDecimal factorFhm) {}
}
```

### Excepciones de Dominio

```java
// domain/exception/CotizacionInvalidaException.java
public class CotizacionInvalidaException extends RuntimeException {
    public CotizacionInvalidaException(String message) {
        super(message);
    }
}

// domain/exception/ZoneFactorNoEncontradoException.java
public class ZoneFactorNoEncontradoException extends RuntimeException {
    public ZoneFactorNoEncontradoException(String message) {
        super(message);
    }
    public ZoneFactorNoEncontradoException(String message, Throwable cause) {
        super(message, cause);
    }
}
```

### Configuración de Propiedades

```yaml
# application.yml
calculo:
  recargo-comercial: 1.25  # Factor multiplicador; nunca debe ser 1.0

plataforma-core-ohs:
  url: ${PLATAFORMA_CORE_OHS_URL:http://localhost:8081}

spring:
  mvc:
    problemdetails:
      enabled: true
```

### Manejo Global de Excepciones

```java
// infrastructure/config/GlobalExceptionHandler.java — cambios existentes más:

@ExceptionHandler(CotizacionInvalidaException.class)
public ResponseEntity<ProblemDetail> handleCotizacionInvalida(
        CotizacionInvalidaException ex, HttpServletRequest req) {
    ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.UNPROCESSABLE_ENTITY);
    pd.setDetail(ex.getMessage());
    pd.setProperty("instance", req.getRequestURI());
    return ResponseEntity.unprocessableEntity()
            .contentType(MediaType.valueOf("application/problem+json"))
            .body(pd);
}

@ExceptionHandler(ZoneFactorNoEncontradoException.class)
public ResponseEntity<ProblemDetail> handleZoneFactorNoEncontrado(
        ZoneFactorNoEncontradoException ex, HttpServletRequest req) {
    ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.UNPROCESSABLE_ENTITY);
    pd.setDetail("Factor de zona no encontrado: " + ex.getMessage());
    pd.setProperty("instance", req.getRequestURI());
    return ResponseEntity.unprocessableEntity()
            .contentType(MediaType.valueOf("application/problem+json"))
            .body(pd);
}
```

### Frontend (Angular)

#### Page: TermsConditionsPage
```typescript
// src/app/ui/cotizacion/pages/terms-conditions.page.ts
@Component({
  selector: 'app-terms-conditions-page',
  standalone: true,
  imports: [CommonModule, ResumenFinancieroComponent, DesgloseUbicacionesComponent, CalcularButtonComponent],
  template: `
    <div class="container">
      <h1>Términos y Condiciones — Resumen Financiero</h1>

      @if (finanzas(); as finanzas) {
        <app-resumen-financiero [finanzas]="finanzas"></app-resumen-financiero>
        <app-desglose-ubicaciones [desglose]="finanzas.desgloseUbicaciones"></app-desglose-ubicaciones>
      } @else {
        <p>Cargando datos financieros...</p>
      }

      <app-calcular-button 
        [puedeCalcular]="puedeCalcular()"
        (onCalcular)="calcularPrima()">
      </app-calcular-button>
    </div>
  `
})
export class TermsConditionsPage implements OnInit {
  private route = inject(ActivatedRoute);
  private calcularUseCase = inject(CalcularPrimaUseCase);
  private cotizacionRepo = inject(CotizacionHttpRepository);

  folio = signal<string>('');
  finanzas = signal<FinanzasModel | null>(null);
  ubicaciones = signal<UbicacionModel[]>([]);
  version = signal<number>(1);

  puedeCalcular = computed(() => {
    const locs = this.ubicaciones();
    return locs.length > 0 && locs.every(u => u.coberturas && u.coberturas.length > 0);
  });

  ngOnInit() {
    this.route.params.pipe(
      takeUntilDestroyed()
    ).subscribe(params => {
      this.folio.set(params['folio']);
      this.cargarCotizacion();
    });
  }

  private cargarCotizacion() {
    this.cotizacionRepo.obtener(this.folio()).pipe(
      takeUntilDestroyed()
    ).subscribe(cot => {
      this.ubicaciones.set(cot.ubicaciones || []);
      this.version.set(cot.version);
      if (cot.estado === 'CALCULADA' && cot.finanzas) {
        this.finanzas.set(cot.finanzas);
      }
    });
  }

  calcularPrima() {
    const command = { numeroFolio: this.folio(), version: this.version() };
    this.calcularUseCase.execute(command).pipe(
      takeUntilDestroyed()
    ).subscribe(
      finanzas => this.finanzas.set(finanzas),
      error => console.error('Error en cálculo:', error)
    );
  }
}
```

#### Component: ResumenFinancieroComponent (dumb)
```typescript
// src/app/ui/cotizacion/components/resumen-financiero.component.ts
@Component({
  selector: 'app-resumen-financiero',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="resumen-financiero">
      <h2>Resumen Financiero</h2>
      <dl>
        <dt>Prima Neta Total</dt>
        <dd>{{ finanzas.primaNetaTotal | currency }}</dd>
        <dt>Recargo Comercial</dt>
        <dd>{{ finanzas.recargoComercial }}x</dd>
        <dt>Prima Comercial Total</dt>
        <dd class="monto-principal">{{ finanzas.primaComercialTotal | currency }}</dd>
        <dt>Fecha de Cálculo</dt>
        <dd>{{ finanzas.fechaCalculo | date: 'medium' }}</dd>
      </dl>
    </div>
  `,
  styles: [`
    .monto-principal { font-weight: bold; font-size: 1.2em; }
  `]
})
export class ResumenFinancieroComponent {
  @Input() finanzas!: FinanzasModel;
}
```

#### Component: DesgloseUbicacionesComponent (expandable)
```typescript
// src/app/ui/cotizacion/components/desglose-ubicaciones.component.ts
@Component({
  selector: 'app-desglose-ubicaciones',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="desglose">
      <h3>Desglose por Ubicación</h3>
      @for (ubi of desglose; track ubi.codigoPostal) {
        <details class="ubicacion-item">
          <summary>
            {{ ubi.codigoPostal }} — Prima: {{ ubi.primaNeta | currency }}
          </summary>
          <table>
            <thead>
              <tr>
                <th>Cobertura</th>
                <th>Tasa Base</th>
                <th>Suma Asegurada</th>
                <th>Prima</th>
              </tr>
            </thead>
            <tbody>
              @for (cob of ubi.coberturas; track cob.claveIncendio) {
                <tr>
                  <td>{{ cob.claveIncendio }}</td>
                  <td>{{ cob.tasaBase }}</td>
                  <td>{{ cob.sumaAsegurada | currency }}</td>
                  <td>{{ cob.prima | currency }}</td>
                </tr>
              }
            </tbody>
          </table>
        </details>
      }
    </div>
  `
})
export class DesgloseUbicacionesComponent {
  @Input() desglose!: DesgloseUbicacionModel[];
}
```

#### Component: CalcularButtonComponent
```typescript
// src/app/ui/cotizacion/components/calcular-button.component.ts
@Component({
  selector: 'app-calcular-button',
  standalone: true,
  template: `
    <button 
      data-testid="btn-calcular"
      [disabled]="!puedeCalcular()"
      (click)="onCalcular.emit()">
      Calcular Prima
    </button>
  `
})
export class CalcularButtonComponent {
  @Input() puedeCalcular = signal(false);
  @Output() onCalcular = new EventEmitter<void>();
}
```

#### Use Case: CalcularPrimaUseCase
```typescript
// src/app/application/cotizacion/calcular-prima.usecase.ts
@Injectable({ providedIn: 'root' })
export class CalcularPrimaUseCase {
  private repo = inject(CotizacionHttpRepository);

  execute(command: { numeroFolio: string; version: number }): Observable<FinanzasModel> {
    return this.repo.calcularPrima(command.numeroFolio, { version: command.version });
  }
}
```

---

## 3. LISTA DE TAREAS

### Backend — plataforma-danos-back

#### Domain & Ports
- [ ] Crear `domain/model/vo/FinanzasDoc.java` con records `DesgloseUbicacionDoc`, `DesgloseCoberturDoc`
- [ ] Crear `domain/model/vo/ZoneFactor.java` record con nivelZona, factorTEV, factorFHM
- [ ] Actualizar `domain/model/Cotizacion.java`: agregar método `validarParaCalculo()`, `marcarComoCalculada(FinanzasDoc)`
- [ ] Crear `domain/port/in/CalcularPrimaUseCase.java` interface con command y response
- [ ] Crear `domain/port/out/ZoneFactorLookupPort.java` interface para lookup de factores
- [ ] Crear excepciones: `CotizacionInvalidaException.java`, `ZoneFactorNoEncontradoException.java`

#### Domain Service
- [ ] Crear `domain/service/CalculoPrimaService.java` implementando `CalcularPrimaUseCase`
  - [ ] Inyectar `CotizacionRepositoryPort`, `ZoneFactorLookupPort`, propiedad `calculo.recargo-comercial`
  - [ ] Implementar lógica: validación → deduplicación de zonas → cálculo → transacción atómica
  - [ ] Verificar optimistic locking (validar `version`)
  - [ ] Mapear `FinanzasDoc` a `FinanzasResponse`

#### Persistencia
- [ ] Crear migration `V7__add_finanzas_to_cotizaciones.sql`
  - [ ] `ALTER TABLE cotizaciones ADD COLUMN finanzas JSONB DEFAULT NULL;`
- [ ] Actualizar `infrastructure/adapter/out/persistence/entity/CotizacionEntity.java`
  - [ ] Agregar campo `finanzas` con `@JdbcTypeCode(SqlTypes.JSON)`

#### HTTP Adapter (plataforma-core-ohs)
- [ ] Crear `infrastructure/adapter/out/client/CoreOhsZoneFactorAdapter.java`
  - [ ] Implementar `ZoneFactorLookupPort`
  - [ ] GET `{coreOhsBaseUrl}/v1/zone-factors/{nivelZona}`
  - [ ] Manejo de errores: `ZoneFactorNoEncontradoException` en 404 o 422

#### REST Controller
- [ ] Actualizar `infrastructure/adapter/in/web/CotizacionController.java`
  - [ ] Inyectar `CalcularPrimaUseCase`
  - [ ] Crear endpoint: `POST /api/v1/cotizaciones/{folio}/calcular`
    - [ ] Body: `CalcularPrimaRequest { version: int }`
    - [ ] Response: `FinanzasResponse`
    - [ ] Guard: `@PreAuthorize("hasRole('EJECUTIVO_CUENTA')")`
  - [ ] Crear endpoint: `GET /api/v1/cotizaciones/{folio}/finanzas`
    - [ ] Response: `FinanzasResponse`
    - [ ] Guard: `@PreAuthorize("hasRole('EJECUTIVO_CUENTA')")`

#### DTOs
- [ ] Crear `infrastructure/adapter/in/web/dto/CalcularPrimaRequest.java`
- [ ] Crear `infrastructure/adapter/in/web/dto/FinanzasResponse.java`
- [ ] Crear `infrastructure/adapter/in/web/dto/DesgloseUbicacionResponse.java`
- [ ] Crear `infrastructure/adapter/in/web/dto/DesgloseCoberturResponse.java`

#### Configuración Global
- [ ] Actualizar `infrastructure/config/GlobalExceptionHandler.java`
  - [ ] Agregar handler para `CotizacionInvalidaException` → 422 RFC 7807
  - [ ] Agregar handler para `ZoneFactorNoEncontradoException` → 422 RFC 7807
  - [ ] Mantener handler para `OptimisticLockingFailureException` → 409

#### Properties
- [ ] Actualizar `application.yml`
  - [ ] Agregar `calculo.recargo-comercial: 1.25` (default)
  - [ ] Agregar `plataforma-core-ohs.url` con env var

#### Tests — Backend
- [ ] **CalculoPrimaServiceTest** (JUnit 5 + Mockito)
  - [ ] Caso: cálculo exitoso con ubicaciones y coberturas válidas
  - [ ] Caso: error si versión no coincide (optimistic locking)
  - [ ] Caso: error si zona no existe en plataforma-core-ohs
  - [ ] Caso: deduplicación de zonas (máximo 1 llamada por zona única)
  - [ ] Caso: prima = 0 si no hay ubicaciones o coberturas
  - [ ] Cobertura mínima ≥ 80%

- [ ] **CotizacionControllerTest** (@WebMvcTest)
  - [ ] POST /api/v1/cotizaciones/{folio}/calcular: 200 OK con respuesta
  - [ ] POST sin version: 400 Bad Request
  - [ ] POST con version desactualizada: 409 Conflict
  - [ ] GET /api/v1/cotizaciones/{folio}/finanzas: 200 OK
  - [ ] GET en cotización no calculada: 422 Unprocessable Entity

- [ ] **CoreOhsZoneFactorAdapterTest** (@ExtendWith(MockitoExtension.class))
  - [ ] Caso: obtener factores exitosamente
  - [ ] Caso: zona no encontrada → ZoneFactorNoEncontradoException
  - [ ] Caso: servicio no disponible → excepción

### Frontend — cotizador-danos-web

#### Domain & Models
- [ ] Crear `src/app/domain/cotizacion/model/finanzas.model.ts`
  - [ ] Interfaces: `FinanzasModel`, `DesgloseUbicacionModel`, `DesgloseCoberturModel`

#### Use Cases
- [ ] Crear `src/app/application/cotizacion/calcular-prima.usecase.ts`
  - [ ] Inyectar `CotizacionHttpRepository`
  - [ ] `execute(command)`: `Observable<FinanzasModel>`

#### Infrastructure
- [ ] Actualizar `src/app/infrastructure/cotizacion/http/cotizacion-http.repository.ts`
  - [ ] Agregar método `calcularPrima(folio: string, request: { version: number }): Observable<FinanzasModel>`
  - [ ] Agregar método `obtenerFinanzas(folio: string): Observable<FinanzasModel>`

#### Pages
- [ ] Crear `src/app/ui/cotizacion/pages/terms-conditions.page.ts`
  - [ ] Signal `finanzas` para almacenar resultado
  - [ ] Signal `ubicaciones` para validar estado
  - [ ] Computed signal `puedeCalcular` derivado de ubicaciones
  - [ ] Método `calcularPrima()`: llamar use case y actualizar signal
  - [ ] Template con `ResumenFinancieroComponent`, `DesgloseUbicacionesComponent`, `CalcularButtonComponent`

#### Components (dumb)
- [ ] Crear `src/app/ui/cotizacion/components/resumen-financiero.component.ts`
  - [ ] @Input finanzas: FinanzasModel
  - [ ] Mostrar primaNetaTotal, recargoComercial, primaComercialTotal, fechaCalculo

- [ ] Crear `src/app/ui/cotizacion/components/desglose-ubicaciones.component.ts`
  - [ ] @Input desglose: DesgloseUbicacionModel[]
  - [ ] `<details>` expandible por ubicación
  - [ ] Tabla con claveIncendio, tasaBase, sumaAsegurada, prima

- [ ] Crear `src/app/ui/cotizacion/components/calcular-button.component.ts`
  - [ ] @Input puedeCalcular: signal<boolean>
  - [ ] @Output onCalcular: EventEmitter<void>
  - [ ] Botón deshabilitado si puedeCalcular = false
  - [ ] `data-testid="btn-calcular"`

#### Routes
- [ ] Agregar ruta en `app.routes.ts`: `{ path: 'quotes/:folio/terms-and-conditions', component: TermsConditionsPage, canActivate: [authGuard] }`

#### Tests — Frontend
- [ ] **CalcularPrimaUseCaseTest** (Jest)
  - [ ] Ejecuta exitosamente y retorna FinanzasModel
  - [ ] Maneja errores HTTP (409, 422, 500)

- [ ] **TermsConditionsPageTest** (Jest + TestBed)
  - [ ] Botón "Calcular Prima" habilitado si hay ubicaciones con coberturas
  - [ ] Botón deshabilitado si ubicaciones está vacío
  - [ ] Click en botón llama al use case
  - [ ] Muestra finanzas después de cálculo exitoso
  - [ ] Muestra error si cálculo falla

- [ ] **ResumenFinancieroComponentTest** (Jest + TestBed)
  - [ ] Renderiza primaNetaTotal, primaComercialTotal, recargoComercial
  - [ ] Formatea montos como currency

- [ ] **DesgloseUbicacionesComponentTest** (Jest + TestBed)
  - [ ] Renderiza table con coberturas
  - [ ] `<details>` es expandible (check nativa HTML)

- [ ] **CalcularButtonComponentTest** (Jest + TestBed)
  - [ ] Botón deshabilitado cuando puedeCalcular = false
  - [ ] Botón habilitado cuando puedeCalcular = true
  - [ ] Emite onCalcular al hacer click

### Database

- [ ] Ejecutar migration `V7__add_finanzas_to_cotizaciones.sql` en dev + staging
- [ ] Verificar constraint en `finanzas`: NOT NULL after calculation, DEFAULT NULL before
- [ ] Índice (opcional): `CREATE INDEX idx_cotizaciones_estado_calculada ON cotizaciones(estado_cotizacion) WHERE estado_cotizacion = 'CALCULADA';`

### QA / Integration

- [ ] **Smoke Test**: flujo completo cálculo prima
  - [ ] Crear cotización → agregar ubicaciones → agregar coberturas → POST /calcular → GET /finanzas → validar montos
  
- [ ] **Regresión**: validación y errores
  - [ ] Optimistic locking: dos usuarios simultáneos, solo uno actualiza
  - [ ] Zona no existe: HTTP 422 con detalle
  - [ ] Sin ubicaciones: HTTP 422 con detalle
  - [ ] Recargo comercial NO es parámetro: ignorar si viene en request
  
- [ ] **Performance**: deduplicación de zonas
  - [ ] Medir: 10 ubicaciones, 3 zonas únicas → máximo 3 llamadas a plataforma-core-ohs
  
- [ ] **E2E Angular**: terms-conditions page
  - [ ] Navegar a /quotes/{folio}/terms-and-conditions
  - [ ] Botón "Calcular Prima" está deshabilitado al inicio
  - [ ] Agregar ubicaciones y coberturas (vía API mock o fixture)
  - [ ] Botón se habilita
  - [ ] Click dispara cálculo
  - [ ] Resumen y desglose se renderizan correctamente

### Documentation

- [ ] Actualizar `CLAUDE.md` con referencias a SPEC-006
- [ ] Documentar en API Swagger: `POST /api/v1/cotizaciones/{folio}/calcular`, `GET /api/v1/cotizaciones/{folio}/finanzas`
- [ ] Comentarios de código en `CalculoPrimaService` explicando fórmula y caché de factores

---

## Notas de Implementación

1. **Optimistic Locking**: Spring Data JPA maneja automáticamente `@Version`. Si `version` en request no coincide, lanza `OptimisticLockingFailureException` → capturada en handler → 409.

2. **Caché de Factores en Memoria**: No usar Redis. El Map<String, ZoneFactor> vive en el método `calcular()` y se descarta al terminar. Deduplicación ocurre con Stream + Set.

3. **Atomicidad**: Una sola llamada a `cotizacionRepo.save(cotizacion)` actualiza estado + finanzas + version en la misma transacción SQL.

4. **Recargo Comercial**: Lee de `application.yml` property `calculo.recargo-comercial`. Nunca desde request ni BD. Config por entorno (dev, staging, prod).

5. **Frontend**: Signals reactivos + computed = sin necesidad de RxJS manual. `takeUntilDestroyed()` maneja cleanup automático.

