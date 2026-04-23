---
id: SPEC-007
status: IMPLEMENTED
feature: catalogo-referencia-core-ohs
created: 2026-04-19
updated: 2026-04-20
author: spec-generator
version: "2.0"
related-specs:
  - SPEC-002
  - SPEC-006
  - SPEC-008
---

# SPEC-007 — Catálogos de Referencia — plataforma-core-ohs

## 1. REQUERIMIENTOS

### Historias de Usuario

#### HU-07-001: Gestionar agentes aseguradores
Como administrador de la plataforma, quiero mantener un catálogo centralizado de agentes (brokers/ejecutivos) para que plataforma-danos-back pueda validar el agente asignado a una cotización sin duplicar datos.

**Criterios de Aceptación (Gherkin):**
```gherkin
Escenario: Crear agente nuevo
  Dado que soy usuario ADMINISTRADOR
  Y tengo acceso a POST /v1/agents
  Cuando envío { nombre: "Juan Pérez", tipo_identificacion: "CC", numero_identificacion: "1234567890", email: "juan@broker.com", telefono: "+573001234567" }
  Entonces se crea agente con id UUID
  Y se retorna HTTP 201 Created con agente completo
  Y numero_identificacion es UNIQUE en BD

Escenario: Error: usuario sin rol ADMINISTRADOR
  Dado que soy usuario EJECUTIVO_CUENTA
  Cuando intento POST /v1/agents
  Entonces se retorna HTTP 403 Forbidden

Escenario: Listar agentes
  Dado 50 agentes activos en BD
  Cuando GET /v1/agents?page=0&size=20
  Entonces se retorna HTTP 200 con Page[AgentResponse] paginado

Escenario: Buscar agente por ID
  Dado un agente con id = "550e8400-e29b-41d4-a716-446655440000"
  Cuando GET /v1/agents/{id}
  Entonces se retorna HTTP 200 con AgentResponse

Escenario: Actualizar agente
  Dado un agente existente
  Cuando PUT /v1/agents/{id} con cambios en nombre o teléfono
  Entonces se actualiza y se retorna HTTP 200

Escenario: Desactivar agente (soft delete)
  Dado un agente activo
  Cuando PUT /v1/agents/{id} con activo = false
  Entonces se marca como inactivo (activo = false)
  Y no aparece en listados por defecto
```

#### HU-07-002: Gestionar códigos postales y zonas geográficas
Como jefe de riesgos, quiero que exista un catálogo de códigos postales mapeados a nivel de zona (para cálculo de factores) y municipio/estado, para validar ubicaciones en cotizaciones.

**Criterios de Aceptación (Gherkin):**
```gherkin
Escenario: Crear código postal con zona
  Dado que soy usuario ADMINISTRADOR
  Cuando POST /v1/zip-codes { codigo_postal: "280015", nivel_zona: "A", colonia: "Centro", municipio: "Bogotá", estado_geo: "Cundinamarca" }
  Entonces se crea registro con código postal como clave primaria
  Y se retorna HTTP 201 Created

Escenario: Código postal debe tener 6 dígitos
  Dado un intento de crear código postal "12345" (5 dígitos)
  Cuando POST /v1/zip-codes
  Entonces se retorna HTTP 422 Unprocessable Entity "Código postal debe tener 6 dígitos"

Escenario: Buscar zona por código postal
  Dado código postal "280015" mapeado a nivel_zona "A"
  Cuando GET /v1/zip-codes/280015
  Entonces se retorna HTTP 200 { codigo_postal, nivel_zona, colonia, municipio, estado_geo }

Escenario: Listar códigos postales por zona
  Dado 100 códigos postales, 30 en zona "A"
  Cuando GET /v1/zip-codes?nivel_zona=A&page=0&size=20
  Entonces se retorna HTTP 200 con Page paginado filtrando por zona

Escenario: Actualizar código postal
  Dado un código postal existente
  Cuando PUT /v1/zip-codes/280015 con cambios en colonia o municipio
  Entonces se actualiza y se retorna HTTP 200
```

#### HU-07-003: Gestionar tarifas de incendio
Como actuario, quiero mantener tarifas base de incendio por clave de cobertura para que plataforma-danos-back use esos valores en cálculos.

**Criterios de Aceptación (Gherkin):**
```gherkin
Escenario: Crear tarifa de incendio
  Dado que soy usuario ADMINISTRADOR
  Cuando POST /v1/tariffs/fire { clave_incendio: "REST01", tasa_base: 0.025, descripcion: "Riesgo Especial 1" }
  Entonces se crea con clave_incendio como clave primaria
  Y se retorna HTTP 201 Created

Escenario: Listar tarifas de incendio
  Dado 15 tarifas de incendio
  Cuando GET /v1/tariffs/fire
  Entonces se retorna HTTP 200 con List[FireTariffResponse]

Escenario: Buscar tarifa por clave
  Dado clave_incendio = "REST01"
  Cuando GET /v1/tariffs/fire/REST01
  Entonces se retorna HTTP 200 { clave_incendio, tasa_base, descripcion, updated_at }

Escenario: Actualizar tasa base
  Dado una tarifa existente con tasa_base = 0.025
  Cuando PUT /v1/tariffs/fire/REST01 { tasa_base: 0.030 }
  Entonces se actualiza y se retorna HTTP 200

Escenario: Cambio de tasa_base es visible inmediatamente a plataforma-danos-back
  Dado que plataforma-danos-back cachea tarifas en memoria (lifecycle corto)
  Cuando se actualiza una tasa en core-ohs
  Entonces en próxima solicitud de plataforma-danos-back obtiene nuevo valor
  Y no hay caché distribuido que no se invalide
```

#### HU-07-004: Gestionar factores de zona (TEV, FHM)
Como actuario, quiero mantener los factores de zona (TEV = factor técnico, FHM = factor histórico de mortalidad) para que plataforma-danos-back calcule primas correctamente.

**Criterios de Aceptación (Gherkin):**
```gherkin
Escenario: Crear factor de zona
  Dado que soy usuario ADMINISTRADOR
  Cuando POST /v1/zone-factors { nivel_zona: "A", factor_tev: 1.0, factor_fhm: 0.85 }
  Entonces se crea con nivel_zona como clave primaria
  Y se retorna HTTP 201 Created

Escenario: Buscar factor de zona
  Dado nivel_zona = "A" con factores conocidos
  Cuando GET /v1/zone-factors/A
  Entonces se retorna HTTP 200 { nivel_zona, factor_tev, factor_fhm, updated_at }

Escenario: Listar todos los factores de zona
  Dado 12 niveles de zona (A-L)
  Cuando GET /v1/zone-factors
  Entonces se retorna HTTP 200 con List[ZoneFactorResponse]

Escenario: Actualizar factores de zona
  Dado un factor de zona existente
  Cuando PUT /v1/zone-factors/A { factor_tev: 1.05, factor_fhm: 0.82 }
  Entonces se actualiza y se retorna HTTP 200

Escenario: Zona no encontrada
  Dado una solicitud a GET /v1/zone-factors/Z (no existe)
  Cuando plataforma-danos-back intenta obtener factor
  Entonces se retorna HTTP 404 Not Found
  Y plataforma-danos-back lanza ZoneFactorNoEncontradoException
```

#### HU-07-005: Seguridad: autenticación interna con JWT
Como arquitecto de seguridad, quiero que plataforma-core-ohs valide tokens JWT Bearer en TODAS las solicitudes (lecturas y escrituras) para asegurar que solo servicios autorizados accedan a los catálogos.

**Criterios de Aceptación (Gherkin):**
```gherkin
Escenario: Requiere token Bearer válido para cualquier endpoint
  Dado una solicitud a GET /v1/zone-factors sin header Authorization
  Cuando no incluyo token Bearer
  Entonces se retorna HTTP 401 Unauthorized

Escenario: Token JWT válido otorga acceso de lectura
  Dado un token JWT válido con rol EJECUTIVO_CUENTA
  Cuando GET /v1/zone-factors
  Entonces se retorna HTTP 200 (acceso permitido)

Escenario: Rol ADMINISTRADOR requerido para escrituras
  Dado un token JWT con rol EJECUTIVO_CUENTA
  Cuando intento POST /v1/agents
  Entonces se retorna HTTP 403 Forbidden

Escenario: Rol ADMINISTRADOR permite POST/PUT
  Dado un token JWT con rol ADMINISTRADOR
  Cuando POST /v1/agents o PUT /v1/zone-factors
  Entonces operación se completa (200/201)

Escenario: Token expirado
  Dado un token JWT que expiró hace 1 hora
  Cuando envío request con ese token
  Entonces se retorna HTTP 401 Unauthorized "Token expirado"
```

### Reglas de Negocio

1. **Catálogos centralizados**
   - plataforma-core-ohs es el único source-of-truth para agents, zip_codes, fire_tariffs, zone_factors
   - plataforma-danos-back consulta, NUNCA escribe directamente

2. **Seguridad en capas**
   - Todos los endpoints requieren JWT válido
   - Lecturas: cualquier rol autenticado
   - Escrituras (POST/PUT/DELETE): solo ADMINISTRADOR
   - X-Service-Token opcional para llamadas internas backend-to-backend

3. **Unicidad**
   - agents: numero_identificacion UNIQUE
   - zip_codes: codigo_postal PRIMARY KEY (6 dígitos)
   - fire_tariffs: clave_incendio PRIMARY KEY
   - zone_factors: nivel_zona PRIMARY KEY

4. **Soft Delete**
   - agents: activo BOOLEAN, filtro por defecto WHERE activo = true
   - Otros catálogos: sin soft delete (eliminar físicamente o ignorar en versión)

5. **Auditabilidad**
   - Todos los catálogos tienen updated_at TIMESTAMPTZ
   - Para agentes: agregar `usuario_modifico` VARCHAR y `comentario_cambio` TEXT (opcional)

6. **Validación de entrada**
   - codigo_postal: exactamente 6 dígitos, numérico
   - tipo_identificacion: enum (CC, CE, NIT, etc.)
   - numero_identificacion: alfanumérico único
   - email: validación RFC 5322 mínima
   - tasa_base, factor_tev, factor_fhm: DECIMAL(8,4) validado > 0

---

## 2. DISEÑO

### Arquitectura Hexagonal para cada dominio

plataforma-core-ohs tendrá una estructura separada por dominio de catálogo, cada uno con sus capas hexagonales:

```
com.sofka.coreOhs/
├── domain/
│   ├── agent/
│   │   ├── model/
│   │   │   ├── Agent.java (aggregate root)
│   │   │   └── vo/TipoIdentificacion.java
│   │   ├── port/
│   │   │   ├── in/CrearAgentUseCase.java
│   │   │   ├── in/ObtenerAgentUseCase.java
│   │   │   └── out/AgentRepositoryPort.java
│   │   └── service/AgentService.java
│   ├── zipcode/
│   │   ├── model/
│   │   │   ├── ZipCode.java
│   │   │   └── vo/CodigoPostal.java
│   │   ├── port/
│   │   │   ├── in/CrearZipCodeUseCase.java
│   │   │   └── out/ZipCodeRepositoryPort.java
│   │   └── service/ZipCodeService.java
│   ├── firetariff/
│   │   ├── model/FireTariff.java
│   │   ├── port/
│   │   │   ├── in/CrearFireTariffUseCase.java
│   │   │   └── out/FireTariffRepositoryPort.java
│   │   └── service/FireTariffService.java
│   └── zonefactor/
│       ├── model/ZoneFactor.java
│       ├── port/
│       │   ├── in/CrearZoneFactorUseCase.java
│       │   └── out/ZoneFactorRepositoryPort.java
│       └── service/ZoneFactorService.java
├── infrastructure/
│   ├── adapter/
│   │   ├── in/
│   │   │   └── web/
│   │   │       ├── AgentController.java
│   │   │       ├── ZipCodeController.java
│   │   │       ├── FireTariffController.java
│   │   │       ├── ZoneFactorController.java
│   │   │       └── dto/
│   │   │           ├── *Request.java
│   │   │           └── *Response.java
│   │   └── out/
│   │       ├── persistence/
│   │       │   ├── AgentJpaAdapter.java
│   │       │   ├── ZipCodeJpaAdapter.java
│   │       │   ├── FireTariffJpaAdapter.java
│   │       │   ├── ZoneFactorJpaAdapter.java
│   │       │   ├── entity/
│   │       │   ├── repository/
│   │       │   └── mapper/
│   │       └── client/
│   └── config/
│       ├── SecurityConfig.java (JWT validation)
│       ├── JwtService.java
│       ├── JwtAuthFilter.java
│       └── OpenApiConfig.java
└── CoreOhsApplication.java
```

### Modelos de Dominio

#### Agent (Aggregate Root)
```java
// domain/agent/model/Agent.java
@Slf4j
public class Agent {
    private UUID id;
    private String nombre;
    private TipoIdentificacion tipoIdentificacion;  // enum
    private String numeroIdentificacion;             // UNIQUE
    private String email;                            // UNIQUE
    private String telefono;
    private boolean activo;
    private Instant createdAt;
    private Instant updatedAt;

    // Factory
    public static Agent crear(String nombre, TipoIdentificacion tipo,
            String numeroId, String email, String telefono) {
        return new Agent(
            UUID.randomUUID(),
            nombre, tipo, numeroId, email, telefono,
            true,  // activo por defecto
            Instant.now(), Instant.now()
        );
    }

    public void desactivar() {
        this.activo = false;
        this.updatedAt = Instant.now();
    }

    public void actualizar(String nombre, String email, String telefono) {
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.updatedAt = Instant.now();
    }
}

// domain/agent/model/vo/TipoIdentificacion.java
public enum TipoIdentificacion {
    CC("Cédula Ciudadanía"),
    CE("Cédula Extranjería"),
    NIT("NIT"),
    PASAPORTE("Pasaporte");

    private final String descripcion;
    TipoIdentificacion(String descripcion) { this.descripcion = descripcion; }
}
```

#### ZipCode (Aggregate Root)
```java
// domain/zipcode/model/ZipCode.java
public class ZipCode {
    private CodigoPostal codigoPostal;  // PK, value object
    private String nivelZona;           // referencia a ZoneFactor
    private String colonia;
    private String municipio;
    private String estadoGeo;
    private Instant updatedAt;

    public static ZipCode crear(String cp, String zona, String col, String mun, String estado) {
        return new ZipCode(
            new CodigoPostal(cp),
            zona, col, mun, estado,
            Instant.now()
        );
    }
}

// domain/zipcode/model/vo/CodigoPostal.java
public record CodigoPostal(String value) {
    public CodigoPostal {
        if (!value.matches("\\d{6}")) {
            throw new IllegalArgumentException("Código postal debe tener exactamente 6 dígitos");
        }
    }
}
```

#### FireTariff (Aggregate Root)
```java
// domain/firetariff/model/FireTariff.java
public class FireTariff {
    private String claveIncendio;  // PK
    private BigDecimal tasaBase;   // DECIMAL(10,6)
    private String descripcion;
    private Instant updatedAt;

    public static FireTariff crear(String clave, BigDecimal tasa, String descripcion) {
        if (tasa.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Tasa base debe ser > 0");
        }
        return new FireTariff(clave, tasa, descripcion, Instant.now());
    }

    public void actualizarTasa(BigDecimal nuevaTasa) {
        if (nuevaTasa.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Tasa base debe ser > 0");
        }
        this.tasaBase = nuevaTasa;
        this.updatedAt = Instant.now();
    }
}
```

#### ZoneFactor (Aggregate Root)
```java
// domain/zonefactor/model/ZoneFactor.java
public class ZoneFactor {
    private String nivelZona;      // PK
    private BigDecimal factorTEV;  // DECIMAL(8,4)
    private BigDecimal factorFHM;  // DECIMAL(8,4)
    private Instant updatedAt;

    public static ZoneFactor crear(String nivel, BigDecimal tev, BigDecimal fhm) {
        validarFactores(tev, fhm);
        return new ZoneFactor(nivel, tev, fhm, Instant.now());
    }

    public void actualizar(BigDecimal newTEV, BigDecimal newFHM) {
        validarFactores(newTEV, newFHM);
        this.factorTEV = newTEV;
        this.factorFHM = newFHM;
        this.updatedAt = Instant.now();
    }

    private static void validarFactores(BigDecimal tev, BigDecimal fhm) {
        if (tev.compareTo(BigDecimal.ZERO) <= 0 || fhm.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Factores deben ser > 0");
        }
    }
}
```

### Puertos (Output Ports)

```java
// domain/agent/port/out/AgentRepositoryPort.java
public interface AgentRepositoryPort {
    Agent save(Agent agent);
    Optional<Agent> findById(UUID id);
    Optional<Agent> findByNumeroIdentificacion(String numeroId);
    Page<Agent> findAllActivos(Pageable pageable);
}

// domain/zipcode/port/out/ZipCodeRepositoryPort.java
public interface ZipCodeRepositoryPort {
    ZipCode save(ZipCode zipCode);
    Optional<ZipCode> findByCodigoPostal(String codigoPostal);
    Page<ZipCode> findByNivelZona(String nivelZona, Pageable pageable);
}

// domain/firetariff/port/out/FireTariffRepositoryPort.java
public interface FireTariffRepositoryPort {
    FireTariff save(FireTariff tariff);
    Optional<FireTariff> findByClaveIncendio(String clave);
    List<FireTariff> findAll();
}

// domain/zonefactor/port/out/ZoneFactorRepositoryPort.java
public interface ZoneFactorRepositoryPort {
    ZoneFactor save(ZoneFactor factor);
    Optional<ZoneFactor> findByNivelZona(String nivelZona);
    List<ZoneFactor> findAll();
}
```

### Persistencia (JPA Entities)

#### AgentEntity
```java
// infrastructure/adapter/out/persistence/entity/AgentEntity.java
@Entity
@Table(name = "agents")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AgentEntity {
    @Id
    private UUID id;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_identificacion", nullable = false)
    private TipoIdentificacion tipoIdentificacion;

    @Column(name = "numero_identificacion", unique = true, nullable = false)
    private String numeroIdentificacion;

    @Column(name = "email", unique = true, nullable = false)
    private String email;

    @Column(name = "telefono")
    private String telefono;

    @Column(name = "activo", nullable = false)
    private Boolean activo = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;
}
```

#### ZipCodeEntity
```java
// infrastructure/adapter/out/persistence/entity/ZipCodeEntity.java
@Entity
@Table(name = "zip_codes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@IdClass(ZipCodeId.class)
public class ZipCodeEntity {
    @Id
    @Column(name = "codigo_postal", length = 6)
    private String codigoPostal;

    @Column(name = "nivel_zona", nullable = false)
    private String nivelZona;

    @Column(name = "colonia")
    private String colonia;

    @Column(name = "municipio")
    private String municipio;

    @Column(name = "estado_geo")
    private String estadoGeo;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;
}

public record ZipCodeId(String codigoPostal) implements Serializable {}
```

#### FireTariffEntity
```java
// infrastructure/adapter/out/persistence/entity/FireTariffEntity.java
@Entity
@Table(name = "fire_tariffs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FireTariffEntity {
    @Id
    @Column(name = "clave_incendio", length = 20)
    private String claveIncendio;

    @Column(name = "tasa_base", nullable = false, precision = 10, scale = 6)
    private BigDecimal tasaBase;

    @Column(name = "descripcion")
    private String descripcion;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;
}
```

#### ZoneFactorEntity
```java
// infrastructure/adapter/out/persistence/entity/ZoneFactorEntity.java
@Entity
@Table(name = "zone_factors")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ZoneFactorEntity {
    @Id
    @Column(name = "nivel_zona", length = 10)
    private String nivelZona;

    @Column(name = "factor_tev", nullable = false, precision = 8, scale = 4)
    private BigDecimal factorTev;

    @Column(name = "factor_fhm", nullable = false, precision = 8, scale = 4)
    private BigDecimal factorFhm;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;
}
```

### Migraciones Flyway

```sql
-- db/migration/V1__create_agents_table.sql
CREATE TABLE agents (
    id UUID PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    tipo_identificacion VARCHAR(20) NOT NULL,
    numero_identificacion VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    telefono VARCHAR(20),
    activo BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_agents_activo ON agents(activo);

-- db/migration/V2__create_zip_codes_table.sql
CREATE TABLE zip_codes (
    codigo_postal VARCHAR(6) PRIMARY KEY,
    nivel_zona VARCHAR(10) NOT NULL,
    colonia VARCHAR(255),
    municipio VARCHAR(255),
    estado_geo VARCHAR(255),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_zip_codes_zona ON zip_codes(nivel_zona);

-- db/migration/V3__create_fire_tariffs_table.sql
CREATE TABLE fire_tariffs (
    clave_incendio VARCHAR(20) PRIMARY KEY,
    tasa_base DECIMAL(10,6) NOT NULL CHECK (tasa_base > 0),
    descripcion VARCHAR(255),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- db/migration/V4__create_zone_factors_table.sql
CREATE TABLE zone_factors (
    nivel_zona VARCHAR(10) PRIMARY KEY,
    factor_tev DECIMAL(8,4) NOT NULL CHECK (factor_tev > 0),
    factor_fhm DECIMAL(8,4) NOT NULL CHECK (factor_fhm > 0),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
```

### JPA Adapters

```java
// infrastructure/adapter/out/persistence/AgentJpaAdapter.java
@Component
@RequiredArgsConstructor
public class AgentJpaAdapter implements AgentRepositoryPort {
    private final AgentJpaRepository jpaRepository;
    private final AgentMapper mapper;

    @Override
    public Agent save(Agent agent) {
        var entity = mapper.toEntity(agent);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<Agent> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Agent> findByNumeroIdentificacion(String numeroId) {
        return jpaRepository.findByNumeroIdentificacion(numeroId).map(mapper::toDomain);
    }

    @Override
    public Page<Agent> findAllActivos(Pageable pageable) {
        return jpaRepository.findByActivoTrue(pageable).map(mapper::toDomain);
    }
}

// infrastructure/adapter/out/persistence/repository/AgentJpaRepository.java
public interface AgentJpaRepository extends JpaRepository<AgentEntity, UUID> {
    Optional<AgentEntity> findByNumeroIdentificacion(String numeroId);
    Page<AgentEntity> findByActivoTrue(Pageable pageable);
}

// Similar para ZipCodeJpaAdapter, FireTariffJpaAdapter, ZoneFactorJpaAdapter
```

### REST Controllers

```java
// infrastructure/adapter/in/web/ZoneFactorController.java
@RestController
@RequestMapping("/v1/zone-factors")
@Slf4j
public class ZoneFactorController {

    private final CrearZoneFactorUseCase crearUseCase;
    private final ObtenerZoneFactorUseCase obtenerUseCase;
    private final ZoneFactorMapper mapper;

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ZoneFactorResponse> crear(
            @Valid @RequestBody CrearZoneFactorRequest request) {
        var useCase = new CrearZoneFactorCommand(request.nivelZona(), request.factorTev(), request.factorFhm());
        var result = crearUseCase.crear(useCase);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(result));
    }

    @GetMapping("/{nivelZona}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ZoneFactorResponse> obtener(@PathVariable String nivelZona) {
        var result = obtenerUseCase.obtener(nivelZona);
        return ResponseEntity.ok(mapper.toResponse(result));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ZoneFactorResponse>> listarTodos() {
        var result = obtenerUseCase.listarTodos();
        return ResponseEntity.ok(result.stream().map(mapper::toResponse).toList());
    }

    @PutMapping("/{nivelZona}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ZoneFactorResponse> actualizar(
            @PathVariable String nivelZona,
            @Valid @RequestBody ActualizarZoneFactorRequest request) {
        var result = obtenerUseCase.actualizar(nivelZona, request.factorTev(), request.factorFhm());
        return ResponseEntity.ok(mapper.toResponse(result));
    }
}

// Similar para AgentController, ZipCodeController, FireTariffController
```

### DTOs

```java
// infrastructure/adapter/in/web/dto/ZoneFactorResponse.java
public record ZoneFactorResponse(
    String nivelZona,
    BigDecimal factorTev,
    BigDecimal factorFhm,
    Instant updatedAt
) {}

public record CrearZoneFactorRequest(
    @NotBlank String nivelZona,
    @NotNull @DecimalMin("0.0001") BigDecimal factorTev,
    @NotNull @DecimalMin("0.0001") BigDecimal factorFhm
) {}

public record ActualizarZoneFactorRequest(
    @NotNull @DecimalMin("0.0001") BigDecimal factorTev,
    @NotNull @DecimalMin("0.0001") BigDecimal factorFhm
) {}

// Similar para Agent, ZipCode, FireTariff
```

### Seguridad (JWT)

```java
// infrastructure/config/SecurityConfig.java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtAuthFilter jwtAuthFilter) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/v1/zone-factors/**", "/v1/agents/**", "/v1/zip-codes/**", "/v1/tariffs/**")
                    .authenticated()
                .anyRequest().denyAll())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public JwtService jwtService(@Value("${jwt.secret}") String secret) {
        return new JwtService(secret);
    }
}

// infrastructure/config/JwtAuthFilter.java
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        try {
            String token = extractToken(request);
            if (token != null && jwtService.isValid(token)) {
                String role = jwtService.extractRole(token);
                var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role));
                var auth = new UsernamePasswordAuthenticationToken(null, null, authorities);
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        } catch (Exception e) {
            log.error("JWT validation failed: {}", e.getMessage());
        }
        filterChain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }
}
```

---

## 3. LISTA DE TAREAS

### Backend — plataforma-core-ohs

#### Domain — Agents
- [ ] Crear `domain/agent/model/Agent.java` aggregate root
- [ ] Crear `domain/agent/model/vo/TipoIdentificacion.java` enum
- [ ] Crear `domain/agent/port/in/CrearAgentUseCase.java`, `ObtenerAgentUseCase.java`
- [ ] Crear `domain/agent/port/out/AgentRepositoryPort.java`
- [ ] Crear `domain/agent/service/AgentService.java`
- [ ] Excepciones: `AgentYaExisteException.java`, `AgentNoEncontradoException.java`

#### Domain — ZipCodes
- [ ] Crear `domain/zipcode/model/ZipCode.java`
- [ ] Crear `domain/zipcode/model/vo/CodigoPostal.java` record con validación (6 dígitos)
- [ ] Crear `domain/zipcode/port/in/CrearZipCodeUseCase.java`
- [ ] Crear `domain/zipcode/port/out/ZipCodeRepositoryPort.java`
- [ ] Crear `domain/zipcode/service/ZipCodeService.java`

#### Domain — FireTariffs
- [ ] Crear `domain/firetariff/model/FireTariff.java`
- [ ] Crear `domain/firetariff/port/in/CrearFireTariffUseCase.java`
- [ ] Crear `domain/firetariff/port/out/FireTariffRepositoryPort.java`
- [ ] Crear `domain/firetariff/service/FireTariffService.java`

#### Domain — ZoneFactors
- [ ] Crear `domain/zonefactor/model/ZoneFactor.java`
- [ ] Crear `domain/zonefactor/port/in/CrearZoneFactorUseCase.java`, `ObtenerZoneFactorUseCase.java`
- [ ] Crear `domain/zonefactor/port/out/ZoneFactorRepositoryPort.java`
- [ ] Crear `domain/zonefactor/service/ZoneFactorService.java`

#### Persistencia
- [ ] Crear migrations Flyway:
  - [ ] `V1__create_agents_table.sql`
  - [ ] `V2__create_zip_codes_table.sql`
  - [ ] `V3__create_fire_tariffs_table.sql`
  - [ ] `V4__create_zone_factors_table.sql`

- [ ] Crear `infrastructure/adapter/out/persistence/entity/AgentEntity.java`
- [ ] Crear `infrastructure/adapter/out/persistence/entity/ZipCodeEntity.java`
- [ ] Crear `infrastructure/adapter/out/persistence/entity/FireTariffEntity.java`
- [ ] Crear `infrastructure/adapter/out/persistence/entity/ZoneFactorEntity.java`

- [ ] Crear repositories JPA:
  - [ ] `AgentJpaRepository.java` — custom methods: findByActivoTrue, findByNumeroIdentificacion
  - [ ] `ZipCodeJpaRepository.java` — custom: findByNivelZona
  - [ ] `FireTariffJpaRepository.java`
  - [ ] `ZoneFactorJpaRepository.java`

- [ ] Crear JPA adapters:
  - [ ] `AgentJpaAdapter.java`
  - [ ] `ZipCodeJpaAdapter.java`
  - [ ] `FireTariffJpaAdapter.java`
  - [ ] `ZoneFactorJpaAdapter.java`

- [ ] Crear mappers:
  - [ ] `AgentMapper.java` — Agent ↔ AgentEntity
  - [ ] `ZipCodeMapper.java` — ZipCode ↔ ZipCodeEntity
  - [ ] `FireTariffMapper.java`
  - [ ] `ZoneFactorMapper.java`

#### REST Controllers
- [ ] Crear `infrastructure/adapter/in/web/AgentController.java`
  - [ ] POST /v1/agents — `@PreAuthorize("hasRole('ADMINISTRADOR')")`
  - [ ] GET /v1/agents/{id}
  - [ ] GET /v1/agents?page=0&size=20
  - [ ] PUT /v1/agents/{id}

- [ ] Crear `infrastructure/adapter/in/web/ZipCodeController.java`
  - [ ] POST /v1/zip-codes
  - [ ] GET /v1/zip-codes/{codigoPostal}`
  - [ ] GET /v1/zip-codes?nivel_zona=A&page=0&size=20
  - [ ] PUT /v1/zip-codes/{codigoPostal}

- [ ] Crear `infrastructure/adapter/in/web/FireTariffController.java`
  - [ ] POST /v1/tariffs/fire
  - [ ] GET /v1/tariffs/fire
  - [ ] GET /v1/tariffs/fire/{claveIncendio}
  - [ ] PUT /v1/tariffs/fire/{claveIncendio}

- [ ] Crear `infrastructure/adapter/in/web/ZoneFactorController.java`
  - [ ] POST /v1/zone-factors — returns HTTP 201
  - [ ] GET /v1/zone-factors/{nivelZona} — para plataforma-danos-back (SPEC-006)
  - [ ] GET /v1/zone-factors
  - [ ] PUT /v1/zone-factors/{nivelZona}

#### DTOs
- [ ] Crear DTOs para Agent: `CrearAgentRequest.java`, `AgentResponse.java`
- [ ] Crear DTOs para ZipCode: `CrearZipCodeRequest.java`, `ZipCodeResponse.java`
- [ ] Crear DTOs para FireTariff: `CrearFireTariffRequest.java`, `FireTariffResponse.java`
- [ ] Crear DTOs para ZoneFactor: `CrearZoneFactorRequest.java`, `ZoneFactorResponse.java`, `ActualizarZoneFactorRequest.java`

#### Seguridad
- [ ] Crear `infrastructure/config/SecurityConfig.java`
  - [ ] Chain: requiere autenticación en todos los catálogos
  - [ ] Write endpoints: `@PreAuthorize("hasRole('ADMINISTRADOR')")`
  - [ ] Read endpoints: `@PreAuthorize("isAuthenticated()")`

- [ ] Crear `infrastructure/config/JwtService.java` (reutilizar de SPEC-008)
  - [ ] Validar firma JWT
  - [ ] Extraer rol
  - [ ] Manejo de expiración

- [ ] Crear `infrastructure/config/JwtAuthFilter.java` — bearer token extraction

#### Global Error Handling
- [ ] Actualizar `infrastructure/config/GlobalExceptionHandler.java`
  - [ ] `AgentYaExisteException` → 409 Conflict
  - [ ] `AgentNoEncontradoException` → 404 Not Found
  - [ ] `IllegalArgumentException` (validación dominio) → 422 Unprocessable Entity
  - [ ] `MethodArgumentNotValidException` → 422 con detalles de campos
  - [ ] 401 Unauthorized si JWT es inválido/expirado

#### Tests — Backend
- [ ] **AgentServiceTest** (JUnit 5 + Mockito)
  - [ ] Crear agente exitosamente
  - [ ] Error si numero_identificacion ya existe (UNIQUE)
  - [ ] Desactivar agente (activo = false)
  - [ ] Listar solo agentes activos
  - [ ] Cobertura ≥ 80%

- [ ] **ZipCodeServiceTest** (JUnit 5 + Mockito)
  - [ ] Crear código postal válido (6 dígitos)
  - [ ] Error si código < 6 dígitos
  - [ ] Buscar por código postal
  - [ ] Listar por nivel_zona con paginación

- [ ] **FireTariffServiceTest** (JUnit 5 + Mockito)
  - [ ] Crear tarifa con tasa_base > 0
  - [ ] Error si tasa_base <= 0
  - [ ] Actualizar tasa base
  - [ ] Listar todas las tarifas

- [ ] **ZoneFactorServiceTest** (JUnit 5 + Mockito)
  - [ ] Crear factor de zona
  - [ ] Error si factor <= 0
  - [ ] Buscar por nivel_zona
  - [ ] Actualizar factores

- [ ] **AgentControllerTest** (@WebMvcTest)
  - [ ] POST /v1/agents: 201 Created
  - [ ] POST sin ADMINISTRADOR: 403 Forbidden
  - [ ] GET /v1/agents/{id}: 200 OK
  - [ ] GET con página: 200 con Page paginado

- [ ] **ZoneFactorControllerTest** (@WebMvcTest)
  - [ ] POST /v1/zone-factors: 201 Created (solo ADMINISTRADOR)
  - [ ] GET /v1/zone-factors/{nivelZona}: 200 OK
  - [ ] GET /v1/zone-factors: 200 con List
  - [ ] GET sin token: 401 Unauthorized

- [ ] **SecurityTest** (@SpringBootTest)
  - [ ] Requiere JWT en todos los endpoints
  - [ ] Token válido otorga acceso
  - [ ] Token expirado rechazado
  - [ ] Rol ADMINISTRADOR para escrituras

### Database

- [ ] Ejecutar migraciones en dev + staging
- [ ] Verificar índices en campos consultados frecuentemente
- [ ] Backup de datos antes de migración en producción
- [ ] Secuencia de permisos: `GRANT SELECT ON agents TO plataforma_danos_user;`

### Integration Tests

- [ ] **Flujo Agent**: crear → buscar → actualizar → desactivar
- [ ] **Flujo ZipCode**: crear → buscar → listar por zona
- [ ] **Flujo FireTariff**: crear → actualizar tasa → listar
- [ ] **Flujo ZoneFactor**: crear → buscar → actualizar → usar en cálculo (SPEC-006)

### Documentation

- [ ] Swagger/OpenAPI: documentar todos los endpoints
  - [ ] Describir parámetros, respuestas, errores (RFC 7807)
  - [ ] Ejemplo de token JWT en header `Authorization: Bearer ...`

- [ ] README de plataforma-core-ohs: propósito, guía de setup, endpoints

- [ ] Comentarios en código (docstring Java): explicar invariantes de dominio

- [ ] Actualizar CLAUDE.md con referencias a SPEC-007

### Deployment

- [ ] Variable de entorno `JWT_SECRET` mínimo 32 bytes (256 bits) Base64
- [ ] Variable de entorno `PLATAFORMA_CORE_OHS_URL` en plataforma-danos-back para cliente HTTP
- [ ] Configurar CORS si plataforma-core-ohs está en dominio diferente

---

## Notas de Implementación

1. **Sin Firebase**: plataforma-core-ohs usa JWT puro con JJWT (igual que SPEC-008). Validar en `JwtAuthFilter`.

2. **Catálogos inmutables en lectura**: plataforma-danos-back obtiene datos, nunca escribe. Si necesita cambios, contactar a administrador de core-ohs.

3. **Unicidad de identificadores**:
   - Agentes: `numero_identificacion` UNIQUE en BD
   - ZipCodes: `codigo_postal` PRIMARY KEY
   - Otros: claves por dominios específicos

4. **Soft delete solo en Agents**: `activo BOOLEAN`, los demás se eliminan físicamente (o no se eliminan, simplemente se ignoran en nuevas versiones).

5. **Actualización de timestamps**: todos los catálogos tienen `updated_at TIMESTAMPTZ` para auditar cambios.

6. **Paginación**: usar `Spring Data`'s `Pageable` con defaults (page=0, size=20), máximo size=100 para evitar DOS.

7. **Validación de entrada**: usar `@Valid`, `@NotNull`, `@NotBlank`, `@DecimalMin`, etc. en DTOs Request.

8. **Respuestas**: DTOs `Response` (records) son DTOs de salida, NUNCA exponer entidades JPA.

