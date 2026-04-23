---
id: SPEC-002
status: IMPLEMENTED
feature: gestion-folio-cotizacion
created: 2026-04-19
updated: 2026-04-20
author: spec-generator
version: "2.0"
related-specs: [SPEC-003, SPEC-004, SPEC-005, SPEC-006]
---

# Spec: Gestión de Folio de Cotización

> **Estado:** `DRAFT` → aprobar con `status: APPROVED` antes de iniciar implementación.
> **Ciclo de vida:** DRAFT → APPROVED → IN_PROGRESS → IMPLEMENTED → DEPRECATED

---

## 1. REQUERIMIENTOS

### Descripción
Esta épica cubre el ciclo de vida inicial de una cotización de daños: la obtención de un folio oficial único desde `plataforma-core-ohs`, su persistencia idempotente en `plataforma-danos-back` como Agregado Raíz, y la experiencia del Ejecutivo de Cuenta en `cotizador-danos-web` para iniciar una nueva cotización o recuperar una existente desde el dashboard `/cotizador`.

### Requerimiento de Negocio
El Ejecutivo de Cuenta necesita un punto de entrada único al proceso de cotización de daños. Al iniciar, el sistema debe reservar un número de folio oficial irrepetible. Si la operación se reintenta (por error de red o doble clic), el folio no debe duplicarse. Desde el mismo dashboard, el Ejecutivo puede buscar y retomar cotizaciones previas que estén en cualquier estado.

### Historias de Usuario

#### HU-01: Iniciar nueva cotización de daños

```
Como:        Ejecutivo de Cuenta autenticado
Quiero:      iniciar una nueva cotización de daños para un asegurado
Para:        obtener un número de folio oficial único y comenzar la captura de datos

Prioridad:   Alta
Estimación:  M
Dependencias: Ninguna
Capa:        Ambas
```

#### Criterios de Aceptación — HU-01

**Happy Path**
```gherkin
CRITERIO-1.1: Creación exitosa de folio de cotización
  Dado que:  el Ejecutivo de Cuenta autenticado está en /cotizador
  Cuando:    hace clic en "Nueva Cotización"
  Entonces:  el sistema solicita a plataforma-core-ohs un número de folio secuencial oficial
  Y:         plataforma-danos-back persiste la cotización con estadoCotizacion = BORRADOR
  Y:         la SPA navega a /quotes/{numeroFolio}/general-info
  Y:         el header muestra el numeroFolio y el estadoCotizacion = BORRADOR
```

**Error Path**
```gherkin
CRITERIO-1.2: Fallo al generar folio por indisponibilidad de core-ohs
  Dado que:  el Ejecutivo de Cuenta hace clic en "Nueva Cotización"
  Cuando:    plataforma-core-ohs no responde o devuelve error
  Entonces:  plataforma-danos-back responde HTTP 503 con detail descriptivo
  Y:         la SPA muestra mensaje de error y permanece en /cotizador
  Y:         no se crea ninguna cotización huérfana en la base de datos
```

**Edge Case**
```gherkin
CRITERIO-1.3: Idempotencia en creación de folio
  Dado que:  el Ejecutivo de Cuenta envía la solicitud de nueva cotización más de una vez (doble clic o reintento)
  Cuando:    plataforma-danos-back recibe la segunda solicitud con el mismo idempotency-key
  Entonces:  responde HTTP 200 retornando la cotización ya creada
  Y:         no genera un segundo folio ni un registro duplicado
```

---

#### HU-02: Buscar y recuperar cotización existente

```
Como:        Ejecutivo de Cuenta autenticado
Quiero:      buscar una cotización por número de folio o por nombre del asegurado en el dashboard
Para:        retomar o consultar el estado de cotizaciones previas sin perder el avance

Prioridad:   Alta
Estimación:  S
Dependencias: HU-01
Capa:        Ambas
```

#### Criterios de Aceptación — HU-02

**Happy Path**
```gherkin
CRITERIO-2.1: Búsqueda exitosa por número de folio
  Dado que:  el Ejecutivo de Cuenta está en /cotizador
  Cuando:    ingresa un número de folio existente en el campo de búsqueda y confirma
  Entonces:  el sistema lista la cotización correspondiente con su estadoCotizacion, fechaCreacion y nombre del asegurado
  Y:         al seleccionarla, navega a la sección correspondiente según el estadoCotizacion
```

**Error Path**
```gherkin
CRITERIO-2.2: Folio no encontrado
  Dado que:  el Ejecutivo de Cuenta ingresa un número de folio que no existe
  Cuando:    plataforma-danos-back evalúa la búsqueda
  Entonces:  responde HTTP 404 con detail "Cotización no encontrada"
  Y:         la SPA muestra mensaje informativo sin romper el layout del dashboard
```

**Edge Case**
```gherkin
CRITERIO-2.3: Búsqueda sin resultados
  Dado que:  el Ejecutivo de Cuenta busca un término que no coincide con ninguna cotización
  Cuando:    el sistema evalúa el listado
  Entonces:  la tabla muestra estado vacío con texto informativo
  Y:         el botón "Nueva Cotización" permanece habilitado y visible
```

**Edge Case**
```gherkin
CRITERIO-2.4: Paginación con parámetros inválidos
  Dado que:  el Ejecutivo de Cuenta solicita GET /api/v1/cotizaciones con size=200 o page=-1
  Cuando:    plataforma-danos-back valida los parámetros de paginación
  Entonces:  responde HTTP 400 con detail descriptivo del parámetro inválido
  Y:         no ejecuta la consulta en base de datos
```

**Edge Case**
```gherkin
CRITERIO-2.5: Aislamiento por ejecutivo — cotización de otro ejecutivo no visible
  Dado que:  el Ejecutivo A tiene cotizaciones propias y el Ejecutivo B tiene otras distintas
  Cuando:    el Ejecutivo A llama GET /api/v1/cotizaciones
  Entonces:  el sistema retorna únicamente las cotizaciones donde usuario_modifico = uid del Ejecutivo A
  Y:         ninguna cotización del Ejecutivo B aparece en la respuesta
```

---

#### HU-03: Visualizar estado y número de folio en el header de la SPA

```
Como:        Ejecutivo de Cuenta autenticado en el flujo de cotización
Quiero:      ver siempre el numeroFolio y el estadoCotizacion en el header de la aplicación
Para:        mantener contexto permanente de la cotización activa mientras navego entre secciones

Prioridad:   Alta
Estimación:  XS
Dependencias: HU-01
Capa:        Frontend
```

#### Criterios de Aceptación — HU-03

**Happy Path**
```gherkin
CRITERIO-3.1: Header muestra folio y estado durante el flujo
  Dado que:  el Ejecutivo de Cuenta navega entre /quotes/{folio}/general-info, /locations, /technical-info y /terms-and-conditions
  Cuando:    se renderiza cualquier pantalla del flujo de cotización
  Entonces:  el header muestra el numeroFolio activo y el estadoCotizacion actualizado
```

**Error Path**
```gherkin
CRITERIO-3.2: Header sin folio fuera del flujo de cotización
  Dado que:  el Ejecutivo de Cuenta está en /cotizador (dashboard)
  Cuando:    no hay una cotización activa seleccionada
  Entonces:  el header no muestra folio ni estado de cotización
  Y:         muestra únicamente la identidad del usuario autenticado
```

**Edge Case**
```gherkin
CRITERIO-3.3: Sincronización de estado tras operación de guardado parcial
  Dado que:  el Ejecutivo de Cuenta guarda una sección y el estadoCotizacion cambia de BORRADOR a EN_PROCESO
  Cuando:    plataforma-danos-back confirma la actualización
  Entonces:  el header refleja el nuevo estadoCotizacion sin recargar la página
```

---

#### HU-04: Transición de estados del ciclo de vida de la cotización

```
Como:        sistema plataforma-danos-back
Quiero:      gestionar las transiciones válidas entre estados de la cotización
Para:        garantizar integridad del ciclo de vida BORRADOR → EN_PROCESO → CALCULADA

Prioridad:   Alta
Estimación:  S
Dependencias: HU-01
Capa:        Backend
```

#### Criterios de Aceptación — HU-04

**Happy Path**
```gherkin
CRITERIO-4.1: Transición exitosa BORRADOR → EN_PROCESO
  Dado que:  existe una cotización con estadoCotizacion = BORRADOR
  Cuando:    plataforma-danos-back recibe la primera mutación de datos del asegurado (SPEC-003)
  Entonces:  el estadoCotizacion transiciona a EN_PROCESO
  Y:         el campo version se incrementa en 1
  Y:         updated_at refleja el timestamp de la operación
```

**Happy Path**
```gherkin
CRITERIO-4.2: Transición exitosa EN_PROCESO → CALCULADA
  Dado que:  existe una cotización con estadoCotizacion = EN_PROCESO con ubicaciones y coberturas completas
  Cuando:    se ejecuta el cálculo de prima (SPEC-006) y plataforma-danos-back confirma la operación
  Entonces:  el estadoCotizacion transiciona a CALCULADA
  Y:         el campo finanzas queda poblado con los valores calculados
```

**Error Path**
```gherkin
CRITERIO-4.3: Transición inválida rechazada
  Dado que:  existe una cotización con estadoCotizacion = CALCULADA
  Cuando:    plataforma-danos-back intenta transicionar directamente a BORRADOR
  Entonces:  el dominio lanza IllegalStateException
  Y:         la API responde HTTP 422 con detail "Transición de estado no permitida: CALCULADA → BORRADOR"
  Y:         el estadoCotizacion permanece en CALCULADA sin modificarse
```

**Edge Case**
```gherkin
CRITERIO-4.4: Conflicto de concurrencia con optimistic locking
  Dado que:  dos sesiones simultáneas del mismo Ejecutivo tienen la misma cotización cargada con version=3
  Cuando:    ambas sesiones intentan actualizar la cotización al mismo tiempo
  Entonces:  la primera actualización tiene éxito con version=4
  Y:         la segunda actualización recibe HTTP 409 con detail "La cotización fue modificada por otra sesión"
  Y:         la SPA solicita al usuario recargar los datos antes de reintentar
```

---

#### HU-05: Protección de acceso — token y rol

```
Como:        plataforma-danos-back
Quiero:      validar el JWT y el rol en cada operación sobre cotizaciones
Para:        garantizar que solo Ejecutivos de Cuenta autenticados operen sobre sus propias cotizaciones

Prioridad:   Alta
Estimación:  XS
Dependencias: SPEC-008
Capa:        Backend
```

#### Criterios de Aceptación — HU-05

**Error Path**
```gherkin
CRITERIO-5.1: Request sin token JWT rechazado
  Dado que:  un cliente llama POST /api/v1/cotizaciones sin header Authorization
  Cuando:    plataforma-danos-back evalúa la solicitud
  Entonces:  responde HTTP 401 con detail "Token de autenticación requerido"
  Y:         no se genera folio ni se crea ningún registro
```

**Error Path**
```gherkin
CRITERIO-5.2: Token con rol ADMINISTRADOR rechazado para crear cotización
  Dado que:  un usuario con rol ADMINISTRADOR envía POST /api/v1/cotizaciones con token válido
  Cuando:    plataforma-danos-back evalúa el rol del token
  Entonces:  responde HTTP 403 con detail "Rol insuficiente: se requiere EJECUTIVO_CUENTA"
```

**Error Path**
```gherkin
CRITERIO-5.3: Idempotency-Key con formato inválido rechazado
  Dado que:  el cliente envía POST /api/v1/cotizaciones con Idempotency-Key: "no-es-uuid"
  Cuando:    plataforma-danos-back valida el formato del header
  Entonces:  responde HTTP 400 con detail "Idempotency-Key debe ser un UUID v4 válido"
  Y:         no se genera folio ni se contacta plataforma-core-ohs
```

**Edge Case**
```gherkin
CRITERIO-5.4: Token expirado rechazado durante sesión activa
  Dado que:  el Ejecutivo de Cuenta tiene una sesión con JWT expirado (>8h desde emisión)
  Cuando:    intenta crear o listar cotizaciones
  Entonces:  plataforma-danos-back responde HTTP 401 con detail "Token expirado"
  Y:         la SPA redirige al usuario a /login sin perder el número de folio en URL
```

### Reglas de Negocio
1. El `numeroFolio` es generado exclusivamente por `plataforma-core-ohs` mediante un generador secuencial oficial; `plataforma-danos-back` no puede autogenerar folios.
2. La creación de una cotización es idempotente: el cliente debe enviar un `idempotency-key` en el header; un segundo intento con la misma clave retorna la cotización ya existente sin crear duplicados.
3. Los estados válidos de `estadoCotizacion` son: `BORRADOR`, `EN_PROCESO`, `CALCULADA`. Solo `plataforma-danos-back` puede transicionar estados.
4. El `numeroFolio` es la Primary Key del Agregado Raíz en `plataforma-danos-back`.
5. El campo `version` (optimistic locking) se incrementa en cada actualización para evitar sobrescritura concurrente.
6. Solo el Ejecutivo de Cuenta autenticado (JWT Bearer con `ROLE_EJECUTIVO_CUENTA`) puede crear o recuperar cotizaciones.
7. El `usuarioModifico` se registra en cada mutación del agregado usando el `sub` claim del JWT.
8. Las transiciones de estado son unidireccionales: `BORRADOR → EN_PROCESO → CALCULADA`; no se permiten retrocesos.
9. Un conflicto de versión (`@Version`) debe retornar HTTP 409; el cliente debe recargar el recurso antes de reintentar.

---

## 2. DISEÑO

### Modelos de Datos

#### Entidades afectadas
| Entidad | Almacén | Cambios | Descripción |
|---------|---------|---------|-------------|
| `cotizaciones` | tabla PostgreSQL en `plataforma-danos-back` | nueva | Agregado Raíz que representa la cotización de daños |
| `folio_sequence` | SEQUENCE PostgreSQL en `plataforma-core-ohs` | nueva | Contador atómico secuencial para generación de folios oficiales |

#### Tabla PostgreSQL — `cotizaciones`
```sql
CREATE TABLE cotizaciones (
    id                       UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    numero_folio             VARCHAR(20) UNIQUE NOT NULL,
    estado_cotizacion        VARCHAR(20) NOT NULL DEFAULT 'BORRADOR',
    version                  INTEGER NOT NULL DEFAULT 1,
    usuario_modifico         VARCHAR(255) NOT NULL,
    datos_asegurado          JSONB,
    ubicaciones              JSONB NOT NULL DEFAULT '[]',
    coberturas_por_ubicacion JSONB NOT NULL DEFAULT '[]',
    finanzas                 JSONB,
    agente_id                UUID,
    vigencia_inicio          DATE,
    vigencia_fin             DATE,
    created_at               TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at               TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX idx_cotizaciones_folio ON cotizaciones(numero_folio);
CREATE INDEX idx_cotizaciones_usuario_fecha ON cotizaciones(usuario_modifico, updated_at DESC);
CREATE SEQUENCE folio_sequence START 1 INCREMENT 1;
```

#### Domain Model — `Cotizacion.java` (agregado raíz)
```java
package com.sofka.cotizador.domain.model;

public class Cotizacion {
    private String numeroFolio;              // PK
    private EstadoCotizacion estadoCotizacion;
    private Integer version;                 // optimistic locking
    private String usuarioModifico;          // UID del usuario
    private DatosAsegurado datosAsegurado;   // sub-agregado
    private List<Ubicacion> ubicaciones;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaUltimaActualizacion;
    
    public void transicionarAEnProceso() {
        // validar estado actual == BORRADOR
        this.estadoCotizacion = EstadoCotizacion.EN_PROCESO;
        // version se incrementa en el adapter
    }
}

public enum EstadoCotizacion {
    BORRADOR, EN_PROCESO, CALCULADA
}
```

#### JPA Entity — `CotizacionEntity.java`
```java
package com.sofka.cotizador.infrastructure.adapter.out.persistence.entity;

@Entity
@Table(name = "cotizaciones")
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
    @Column(name = "version")
    private Integer version;

    @Column(name = "usuario_modifico", nullable = false)
    private String usuarioModifico;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "datos_asegurado", columnDefinition = "jsonb")
    private DatosAseguradoDoc datosAsegurado;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "ubicaciones", columnDefinition = "jsonb")
    private List<UbicacionDoc> ubicaciones = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;
}
```

#### Idempotency Keys Table — `idempotency_keys`
```sql
CREATE TABLE idempotency_keys (
    key         VARCHAR(36) PRIMARY KEY,
    response    JSONB NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_idempotency_keys_created_at ON idempotency_keys(created_at);
```

#### Índices / Constraints
- `cotizaciones`: índice único en `numero_folio` para garantizar integridad del folio.
- `cotizaciones`: índice compuesto `(usuario_modifico, updated_at DESC)` para listado por ejecutivo.
- `folio_sequence`: SEQUENCE PostgreSQL nativa — atómica sin colisiones bajo concurrencia.
- `idempotency_keys`: índice en `created_at` para cleanup automático (job scheduled cada hora).

---

### API Endpoints

#### plataforma-core-ohs

##### POST /v1/folios
- **Descripción**: Genera y reserva un nuevo número de folio oficial único.
- **Auth requerida**: sí (JWT Bearer token de servicio).
- **Request Body**: `{}` (sin cuerpo; el servidor usa la SEQUENCE configurada)
- **Response 201**:
  ```json
  { "numero_folio": "COT-000123" }
  ```
- **Response 503**: generador de folios no disponible.

**Implementación Backend (Java):**
```java
@PostMapping("/v1/folios")
@PreAuthorize("hasRole('ADMINISTRADOR')")  // token de servicio
public ResponseEntity<CotizacionFolioResponse> generarFolio() {
    String numeroFolio = cotizacionService.generarNuevoFolio();
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(new CotizacionFolioResponse(numeroFolio));
}

// En service/repository:
@Query(value = "SELECT 'COT-' || LPAD(CAST(nextval('folio_sequence') AS TEXT), 6, '0')", nativeQuery = true)
String nextFolioValue();
```

---

#### plataforma-danos-back

##### POST /api/v1/cotizaciones
- **Descripción**: Inicia una nueva cotización de daños. Obtiene el folio de core-ohs y persiste el agregado.
- **Auth requerida**: sí (JWT Bearer token con `ROLE_EJECUTIVO_CUENTA`).
- **Headers adicionales**: `Idempotency-Key: <uuid>` (requerido; UUID v4).
- **Request Body**: `{}` (el folio se obtiene internamente desde core-ohs)
- **Response 201**:
  ```json
  {
    "numeroFolio": "COT-000123",
    "estadoCotizacion": "BORRADOR",
    "version": 1,
    "usuarioModifico": "uid-firebase-ejecutivo",
    "fechaCreacion": "2026-04-19T14:30:00Z",
    "fechaUltimaActualizacion": "2026-04-19T14:30:00Z"
  }
  ```
- **Response 200**: retorna la cotización existente cuando `Idempotency-Key` ya fue procesada (idempotencia).
- **Response 400**: `Idempotency-Key` ausente en el header o malformado.
- **Response 401**: token ausente, inválido o rol insuficiente.
- **Response 503**: error al contactar plataforma-core-ohs para obtener el folio.

**Implementación Backend (Java):**
```java
@PostMapping("/api/v1/cotizaciones")
@PreAuthorize("hasRole('EJECUTIVO_CUENTA')")
public ResponseEntity<CotizacionResponse> crearCotizacion(
        @RequestHeader("Idempotency-Key") String idempotencyKey,
        Authentication auth) {
    String uid = ((JwtPrincipal) auth.getPrincipal()).getUid();
    CotizacionResponse response = crearCotizacionUseCase.execute(
        new CrearCotizacionCommand(idempotencyKey, uid));
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
}
```

**Idempotency Handling:**
- Check `idempotency_keys` table for existing `key`
- If found, return stored `response` with HTTP 200
- If not found, proceed with creation, store response with TTL 24h

##### GET /api/v1/cotizaciones
- **Descripción**: Lista cotizaciones del Ejecutivo de Cuenta autenticado, con soporte de búsqueda.
- **Auth requerida**: sí.
- **Request Query**:
  - `q` (opcional): búsqueda por `numero_folio` (prefijo, case-insensitive).
  - `page` (opcional, default `1`, min `1`)
  - `size` (opcional, default `20`, max `100`)
- **Response 200**:
  ```json
  {
    "content": [
      {
        "numeroFolio": "COT-000123",
        "estadoCotizacion": "EN_PROCESO",
        "fechaCreacion": "2026-04-18T10:00:00Z",
        "fechaUltimaActualizacion": "2026-04-19T08:15:00Z"
      }
    ],
    "pageable": {
      "pageNumber": 0,
      "pageSize": 20,
      "offset": 0
    },
    "totalElements": 45,
    "totalPages": 3,
    "first": true,
    "last": false
  }
  ```
- **Response 401**: token ausente o inválido.
- **Response 400**: parámetros de paginación inválidos.

**Implementación Backend (Java):**
```java
@GetMapping("/api/v1/cotizaciones")
@PreAuthorize("hasRole('EJECUTIVO_CUENTA')")
public ResponseEntity<Page<CotizacionResponse>> listarCotizaciones(
        @RequestParam(required = false) String q,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        Authentication auth) {
    String uid = ((JwtPrincipal) auth.getPrincipal()).getUid();
    Page<Cotizacion> result = cotizacionRepositoryPort.findByUsuarioModifico(uid, 
        Pageable.ofSize(size).withPage(page));
    if (q != null) {
        result = cotizacionRepositoryPort.findByNumeroFolioLikeAndUsuario(q, uid, 
            Pageable.ofSize(size).withPage(page));
    }
    return ResponseEntity.ok(result.map(cotizacionMapper::toResponse));
}
```

##### GET /api/v1/cotizaciones/{numero_folio}
- **Descripción**: Recupera una cotización completa por número de folio.
- **Auth requerida**: sí.
- **Response 200**: documento completo del agregado con todos los campos.
- **Response 401**: token ausente o inválido.
- **Response 404**: `{ "type": "about:blank", "status": 404, "detail": "Cotización no encontrada", "instance": "/api/v1/cotizaciones/COT-999999" }`.

---

### Diseño Frontend

#### Componentes nuevos (Angular standalone components)
| Componente | Archivo | Input / Output | Descripción |
|------------|---------|------------------|-------------|
| `CotizadorPage` | `src/app/ui/cotizador/pages/cotizador.page.ts` | `—` | Página smart: dashboard principal en `/cotizador` con búsqueda y listado |
| `CotizacionesTableComponent` | `src/app/ui/cotizador/components/cotizaciones-table.component.ts` | `@Input() rows`, `@Output() onPageChange` | Tabla dumb con paginación, columnas: Folio, Estado, Fecha |
| `CotizacionHeaderComponent` | `src/app/ui/shared/components/cotizacion-header.component.ts` | `@Input() numeroFolio`, `@Input() estadoCotizacion` | Barra dumb con folio y estado (visible en flujo de cotización) |

#### Páginas nuevas
| Página | Archivo | Ruta | Protegida |
|--------|---------|------|-----------|
| `CotizadorPage` | `src/app/ui/cotizador/pages/cotizador.page.ts` | `/cotizador` | sí (authGuard) |

#### Signals / State Management
| Señal / Hook | Ubicación | Tipo | Descripción |
|------|---------|---------|-------------|
| `cotizacionActiva$` | `src/app/infrastructure/shared/cotizacion-activa.signal.ts` | signal | Estado global reactivo: `{ numeroFolio: string, estadoCotizacion: EstadoCotizacion }` |
| `useCotizacionesState()` | `src/app/application/cotizacion/use-cases/` | computed + effects | Estado local de página: cotizaciones, paginación, loading, error |

#### Use Cases (services en application layer)
| Use Case | Archivo | Retorna | Descripción |
|---------|---------|---------|-------------|
| `CrearCotizacionUseCase` | `src/app/application/cotizacion/create-cotizacion.usecase.ts` | `Observable<CotizacionModel>` | Genera UUID v4, llama repository |
| `ListarCotizacionesUseCase` | `src/app/application/cotizacion/listar-cotizaciones.usecase.ts` | `Observable<Page<CotizacionModel>>` | Paginación, búsqueda por folio |
| `ObtenerCotizacionUseCase` | `src/app/application/cotizacion/obtener-cotizacion.usecase.ts` | `Observable<CotizacionModel>` | Fetch por numero_folio |

#### HTTP Repositories (infrastructure adapters)
| Repository | Archivo | Endpoint |
|---------|---------|---------|
| `CotizacionHttpRepository` | `src/app/infrastructure/cotizacion/http/cotizacion-http.repository.ts` | `POST /api/v1/cotizaciones`, `GET /api/v1/cotizaciones`, `GET /api/v1/cotizaciones/{numero_folio}` |

#### Interceptors y Guards
| Artefacto | Archivo | Función |
|---------|---------|---------|
| `authGuard` | `src/app/core/guards/auth.guard.ts` | Protege rutas que requieren token JWT |
| `authInterceptor` | `src/app/core/interceptors/auth.interceptor.ts` | Inyecta `Authorization: Bearer <token>` en todos los requests |

### Arquitectura y Dependencias
- **plataforma-core-ohs**: Backend de `plataforma-danos-back` llama internamente a `POST /v1/folios` con token de servicio.
- **plataforma-danos-back**: Backend que persiste cotizaciones en PostgreSQL y expone `/api/v1/cotizaciones*`.
- **cotizador-danos-web**: Angular 19 standalone components; `CotizadorPage` (smart) inyecta use cases, `CotizacionesTableComponent` es dumb.
- **Signals**: `cotizacionActiva$` es signal global (scope: root) alimenta `CotizacionHeaderComponent` en layout.
- **Auth**: JWT Bearer token extraído por `authInterceptor`, UID de usuario disponible en `JwtPayload`.
- Stack: Angular 19 + TypeScript 5.x + RxJS 7.x + HttpClient; sin cambios de dependencias externas.

### Notas de Implementación
- **Idempotency Key**: Generar UUID v4 en cliente con `crypto.randomUUID()` o `uuidv4()` library; enviarlo en header `Idempotency-Key`.
- **Estado BORRADOR**: Establecido por el backend al crear la cotización (SPEC-002).
- **Transición EN_PROCESO**: Ocurre en SPEC-003 al guardar datos generales (este spec solo maneja BORRADOR).
- **Signal Reactiva**: Usar `signal<CotizacionActiva | null>` con `effect()` que reacciona a cambios y actualiza header.
- **Folio Generation**: Todo ocurre en backend; frontend solo recibe `numero_folio` en respuesta 201.
- **Paginación**: Implementar con `Page<T>` de Spring Data; frontend mapea a estructura Angular compatible.

---

## 3. LISTA DE TAREAS

> Checklist accionable para todos los agentes. Marcar cada ítem (`[x]`) al completarlo.
> El Orchestrator monitorea este checklist para determinar el progreso.

### Backend — plataforma-core-ohs (Java + Spring Boot)

#### Migraciones (Flyway)
- [ ] Crear `db/migration/V3__create_folio_sequence.sql` — SEQUENCE PostgreSQL para folio generation

#### Implementación
- [ ] Crear `domain/port/out/FolioGeneratorPort.java` — interface para generar folios
- [ ] Crear `domain/service/FolioGeneratorService.java` — lógica de generación (formato COT-XXXXXX)
- [ ] Crear `infrastructure/adapter/out/persistence/FolioGeneratorJpaAdapter.java` — implementa port, ejecuta SEQUENCE
- [ ] Crear `infrastructure/adapter/in/web/FolioController.java` — `@PostMapping("/v1/folios")`
- [ ] Crear `infrastructure/adapter/in/web/dto/FolioResponse.java` — record con `numeroFolio`

#### Tests — plataforma-core-ohs (JUnit 5 + Mockito)
- [ ] `FolioGeneratorServiceTest.java`:
  - [ ] `test_generarNuevoFolio_conSequenceDisponible_retornaFolioFormato()` — happy path
  - [ ] `test_generarNuevoFolio_secuencialSinColisiones()` — generar 3 folios consecutivos
- [ ] `FolioGeneratorJpaAdapterTest.java` — `@DataJpaTest`:
  - [ ] `test_nextFolioValue_ejecutaSequenceAtomicamente()`
- [ ] `FolioControllerTest.java` — `@WebMvcTest(FolioController.class)`:
  - [ ] `test_postFolios_conTokenValido_retorna201ConFolio()`
  - [ ] `test_postFolios_sinToken_retorna401()`

### Backend — plataforma-danos-back (Java + Spring Boot)

#### Migraciones (Flyway)
- [ ] Crear `db/migration/V5__create_cotizaciones_table.sql` — tabla `cotizaciones` con columns y JSONB
- [ ] Crear `db/migration/V6__create_idempotency_keys_table.sql` — tabla `idempotency_keys` para idempotencia

#### Domain Layer
- [ ] Crear `domain/model/Cotizacion.java` — aggregate root con estado, version, campos básicos
- [ ] Crear `domain/model/EstadoCotizacion.java` — enum `BORRADOR, EN_PROCESO, CALCULADA`
- [ ] Crear `domain/model/vo/NumeroFolio.java` — value object con validación formato COT-XXXXXX
- [ ] Crear `domain/port/in/CrearCotizacionUseCase.java` — interface con `execute(CrearCotizacionCommand)`
- [ ] Crear `domain/port/out/CotizacionRepositoryPort.java` — interface CRUD
- [ ] Crear `domain/port/out/CoreOhsPort.java` — interface para consumir `POST /v1/folios`
- [ ] Crear `domain/service/CrearCotizacionService.java` — implementa use case

#### Infrastructure - Persistence Layer
- [ ] Crear `infrastructure/adapter/out/persistence/entity/CotizacionEntity.java` — `@Entity` con `@Version`
- [ ] Crear `infrastructure/adapter/out/persistence/entity/IdempotencyKeyEntity.java` — para almacenar respuestas
- [ ] Crear `infrastructure/adapter/out/persistence/repository/CotizacionJpaRepository.java` — extends `JpaRepository`
- [ ] Crear `infrastructure/adapter/out/persistence/repository/IdempotencyKeyJpaRepository.java`
- [ ] Crear `infrastructure/adapter/out/persistence/mapper/CotizacionMapper.java` — domain ↔ entity
- [ ] Crear `infrastructure/adapter/out/persistence/CotizacionJpaAdapter.java` — implementa `CotizacionRepositoryPort`
- [ ] Crear `infrastructure/adapter/out/client/CoreOhsHttpAdapter.java` — implementa `CoreOhsPort`, consume `POST /v1/folios`

#### Infrastructure - Web Layer
- [ ] Crear `infrastructure/adapter/in/web/dto/CrearCotizacionRequest.java` — record vacío (request body puede estar vacío)
- [ ] Crear `infrastructure/adapter/in/web/dto/CotizacionResponse.java` — record con `numeroFolio, estadoCotizacion, version, fechaCreacion, etc.`
- [ ] Crear `infrastructure/adapter/in/web/CotizacionController.java`:
  - [ ] `POST /api/v1/cotizaciones` — `@PreAuthorize("hasRole('EJECUTIVO_CUENTA')")`
  - [ ] `GET /api/v1/cotizaciones` — con paginación y búsqueda
  - [ ] `GET /api/v1/cotizaciones/{numero_folio}`
- [ ] Crear `infrastructure/config/IdempotencyKeyInterceptor.java` — middleware para validar header

#### Application / Service Layer
- [ ] Crear `application/service/CrearCotizacionApplicationService.java` — orquesta use case con validaciones adicionales

#### Background Jobs / Scheduled Tasks
- [ ] Crear `infrastructure/config/IdempotencyKeyCleanupScheduler.java` — `@Scheduled` para limpiar keys > 24h

#### Tests — plataforma-danos-back (JUnit 5 + Mockito + @WebMvcTest + @DataJpaTest)
- [ ] `CrearCotizacionServiceTest.java` — `@ExtendWith(MockitoExtension.class)`:
  - [ ] `test_crearCotizacion_conDatosValidos_retornaCotizacionEnBorrador()` — happy path
  - [ ] `test_crearCotizacion_llamaACoreOhsParaObtenerFolio()` — verifica llamada a puerto externo
  - [ ] `test_crearCotizacion_coreOhsNoDisponible_lanzaExcepcion()` — manejo de error externo
- [ ] `CotizacionRepositoryTest.java` — `@DataJpaTest`:
  - [ ] `test_saveCotizacion_persisteYRetornaConId()` — persist and retrieve
  - [ ] `test_findByNumeroFolio_encontrado_retornaOptionalNoVacio()` — búsqueda por PK
  - [ ] `test_findByUsuarioModifico_retornaPaginaConResultados()` — búsqueda por usuario
- [ ] `CotizacionControllerTest.java` — `@WebMvcTest(CotizacionController.class)`:
  - [ ] `test_postCotizaciones_sinIdempotencyKey_retorna400()` — validación de header
  - [ ] `test_postCotizaciones_conIdempotencyKeyValido_retorna201()` — happy path
  - [ ] `test_postCotizaciones_segundoIntentoClaveSameKey_retorna200()` — idempotencia
  - [ ] `test_postCotizaciones_sinToken_retorna401()` — auth required
  - [ ] `test_getCotizaciones_conPaginacion_retorna200PageContent()` — listado
  - [ ] `test_getCotizacionesPorFolio_noExiste_retorna404()` — not found
- [ ] `CoreOhsHttpAdapterTest.java` — `@ExtendWith(MockitoExtension.class)`:
  - [ ] `test_generarFolio_conTokenServicio_retornaNumeroFolio()` — happy path HTTP call
  - [ ] `test_generarFolio_timeoutEnCoreOhs_lanzaExcepcionDeServicio()` — timeout handling

### Frontend — cotizador-danos-web (Angular 19 + TypeScript + Jest)

#### Domain Layer
- [ ] Crear `src/app/domain/cotizacion/model/cotizacion.model.ts` — interface `CotizacionModel`
- [ ] Crear `src/app/domain/cotizacion/model/estado-cotizacion.enum.ts` — enum `BORRADOR, EN_PROCESO, CALCULADA`
- [ ] Crear `src/app/domain/cotizacion/port/cotizacion.repository.port.ts` — interface `CotizacionRepositoryPort`

#### Application Layer
- [ ] Crear `src/app/application/cotizacion/create-cotizacion.usecase.ts` — `@Injectable()` con `execute()`
- [ ] Crear `src/app/application/cotizacion/listar-cotizaciones.usecase.ts`
- [ ] Crear `src/app/application/cotizacion/obtener-cotizacion.usecase.ts`

#### Infrastructure Layer
- [ ] Crear `src/app/infrastructure/cotizacion/http/cotizacion-http.repository.ts` — `@Injectable()` implementa port
- [ ] Crear `src/app/infrastructure/shared/cotizacion-activa.signal.ts` — signal global con estado reactivo

#### UI Layer
- [ ] Crear `src/app/ui/cotizador/pages/cotizador.page.ts` + `.html` + `.css`:
  - [ ] Smart component que inyecta use cases
  - [ ] Gestiona estado con signals / effects
  - [ ] Renderiza `CotizacionesTableComponent`
  - [ ] Maneja crear nueva cotización
  - [ ] Navega a `/quotes/{folio}/general-info`
- [ ] Crear `src/app/ui/cotizador/components/cotizaciones-table.component.ts` + `.html` + `.css`:
  - [ ] Dumb component: `@Input() rows`, `@Output() onPageChange`
  - [ ] Tabla con columnas: Folio, Estado, Fecha Creación
  - [ ] Paginación
- [ ] Crear `src/app/ui/shared/components/cotizacion-header.component.ts` + `.html` + `.css`:
  - [ ] Dumb component: `@Input() numeroFolio`, `@Input() estadoCotizacion`
  - [ ] Mostrar en header durante flujo de cotización

#### Core Layer (Guards, Interceptors, Config)
- [ ] Actualizar `src/app/core/guards/auth.guard.ts` — `CanActivateFn` que protege `/cotizador`
- [ ] Validar/crear `src/app/core/interceptors/auth.interceptor.ts` — inyecta `Authorization: Bearer`
- [ ] Actualizar routing en `src/app/app.routes.ts` — agregar ruta `/cotizador` protegida

#### Tests — Frontend (Jest + TestBed + @testing-library/angular)
- [ ] `cotizador.page.spec.ts`:
  - [ ] `should render cotizaciones table on load`
  - [ ] `should call crearCotizacionUseCase.execute on button click`
  - [ ] `should navigate to /quotes/{folio}/general-info after create success`
  - [ ] `should display error message on create failure`
  - [ ] `should block access without auth guard`
- [ ] `cotizaciones-table.component.spec.ts`:
  - [ ] `should render rows passed via @Input`
  - [ ] `should emit onPageChange when pagination button clicked`
  - [ ] `should show empty state when rows is empty`
- [ ] `cotizacion-header.component.spec.ts`:
  - [ ] `should display numeroFolio and estadoCotizacion from inputs`
  - [ ] `should not render if both inputs are null`
- [ ] `cotizacion-http.repository.spec.ts`:
  - [ ] `should call POST /api/v1/cotizaciones with idempotency key`
  - [ ] `should call GET /api/v1/cotizaciones?q=COT with search param`
  - [ ] `should call GET /api/v1/cotizaciones/{folio}`
- [ ] `create-cotizacion.usecase.spec.ts`:
  - [ ] `should execute repository.crear with generated UUID`

### QA / Testing Strategy
- [ ] Ejecutar skill `/gherkin-case-generator` para ampliar HU-01 a HU-03 con edge cases
- [ ] Ejecutar skill `/risk-identifier` — clasificación ASD (idempotencia, generación atómica, concurrencia)
- [ ] Verificar cobertura test ≥ 80% en domain + service layers
- [ ] E2E: crear cotización SPEC-002, verificar respuesta 201, folio formato COT-XXXXXX, estado BORRADOR
- [ ] E2E: reintento con mismo idempotency-key, verificar respuesta 200 (mismo folio)
- [ ] E2E: simulación de concurrencia (2 navegadores creando cotizaciones simultáneamente)
- [ ] E2E: header Angular refleja nuevo folio sin recarga de página
- [ ] Performance: verificar que SEQUENCE no genera bottleneck (test con 1000 requests concurrentes)
- [ ] Actualizar spec status a `IMPLEMENTED` al completar todos los items
