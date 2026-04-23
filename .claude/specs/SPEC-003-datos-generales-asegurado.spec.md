---
id: SPEC-003
status: IMPLEMENTED
feature: datos-generales-asegurado
created: 2026-04-19
updated: 2026-04-20
country: Colombia
author: spec-generator
version: "2.0"
related-specs: [SPEC-002, SPEC-004]
---

# Spec: Datos Generales del Asegurado

> **Estado:** `DRAFT` → aprobar con `status: APPROVED` antes de iniciar implementación.
> **Ciclo de vida:** DRAFT → APPROVED → IN_PROGRESS → IMPLEMENTED → DEPRECATED

---

## 1. REQUERIMIENTOS

### Descripción
Esta épica cubre la segunda pantalla del flujo de cotización de daños `/quotes/{folio}/general-info`. El Ejecutivo de Cuenta captura los datos del asegurado (nombre, NIT o Cédula de Ciudadanía, domicilio), selecciona el agente responsable desde el catálogo de `plataforma-core-ohs`, configura la vigencia de la póliza y guarda la sección. Al guardar exitosamente, la cotización transiciona de estado `BORRADOR` a `EN_PROCESO`, incrementando el `version` del agregado para garantizar integridad bajo concurrencia optimista.

### Requerimiento de Negocio
El Ejecutivo de Cuenta requiere una interfaz clara para completar los datos generales del asegurado. La sección debe validar el número de identificación fiscal según normas colombianas (NIT para personas jurídicas, Cédula de Ciudadanía para personas naturales), asegurar que el agente seleccionado existe en catálogo, verificar fechas de vigencia válidas (período mínimo de 30 días, fecha inicio no anterior a hoy), y persistir cambios de forma segura contra sobrescritura concurrente utilizando `version` como control optimista.

### Historias de Usuario

#### HU-01: Capturar datos del asegurado

```
Como:        Ejecutivo de Cuenta autenticado
Quiero:      ingresar nombre, NIT o Cédula de Ciudadanía y domicilio del asegurado
Para:        completar la identificación básica del tomador del seguro

Prioridad:   Alta
Estimación:  M
Dependencias: SPEC-002 (HU-01, folio creado en estado BORRADOR)
Capa:        Ambas
```

#### Criterios de Aceptación — HU-01

**Happy Path**
```gherkin
CRITERIO-1.1: Captura exitosa de datos del asegurado
  Dado que:  el Ejecutivo de Cuenta está en /quotes/{folio}/general-info
  Cuando:    completa los campos Nombre, NIT o Cédula y Domicilio con datos válidos
  Y:         hace clic en "Guardar Sección"
  Entonces:  los campos se almacenan sin error de validación inmediato
  Y:         el botón "Guardar" permanece habilitado para permitir reintento
```

**Error Path**
```gherkin
CRITERIO-1.2: NIT o Cédula inválido rechazado
  Dado que:  el Ejecutivo de Cuenta ingresa un número de identificación que no cumple formato colombiano
  Cuando:    intenta guardar la sección
  Entonces:  plataforma-danos-back responde HTTP 400 con detail "Cédula debe tener entre 8 y 10 dígitos (persona natural) o NIT 9 dígitos (persona jurídica)"
  Y:         la SPA muestra error en rojo debajo del campo de identificación
  Y:         los otros campos no se guardan
```

**Edge Case**
```gherkin
CRITERIO-1.3: NIT o Cédula con espacios o caracteres no numéricos
  Dado que:  el Ejecutivo de Cuenta pega un número de identificación con espacios o guiones
  Cuando:    el campo es procesado antes de envío
  Entonces:  la SPA normaliza el valor (trim + eliminar no numéricos)
  Y:         el backend recibe el número limpio y válido
```

---

#### HU-02: Seleccionar agente responsable desde catálogo

```
Como:        Ejecutivo de Cuenta autenticado
Quiero:      buscar y seleccionar un agente de la lista disponible en plataforma-core-ohs
Para:        asignar responsabilidad de la cotización a un agente específico

Prioridad:   Alta
Estimación:  M
Dependencias: HU-01
Capa:        Ambas
```

#### Criterios de Aceptación — HU-02

**Happy Path**
```gherkin
CRITERIO-2.1: Carga y selección de agente exitosa
  Dado que:  la SPA está en /quotes/{folio}/general-info
  Cuando:    se abre el dropdown de Agente
  Entonces:  se consulta GET /v1/agents a plataforma-core-ohs
  Y:         el dropdown muestra lista de agentes con id y nombre
  Y:         el Ejecutivo selecciona un agente
  Y:         el valor se refleja en el campo del formulario
```

**Error Path**
```gherkin
CRITERIO-2.2: Agente no existe en catálogo
  Dado que:  el Ejecutivo intenta guardar la sección con agente_id que no existe en plataforma-core-ohs
  Cuando:    plataforma-danos-back valida la existencia del agente
  Entonces:  responde HTTP 400 con detail "Agente no existe en catálogo"
  Y:         no modifica estado_cotizacion ni version
```

**Edge Case**
```gherkin
CRITERIO-2.3: Fallo al cargar catálogo de agentes
  Dado que:  plataforma-core-ohs no responde o devuelve error en GET /v1/agents
  Cuando:    la SPA intenta llenar el dropdown
  Entonces:  muestra mensaje "No se pudo cargar lista de agentes"
  Y:         deshabilita el campo de Agente temporalmente
  Y:         permite reintentar la carga
```

---

#### HU-03: Configurar vigencia de la póliza

```
Como:        Ejecutivo de Cuenta autenticado
Quiero:      establecer fecha de inicio y fin de vigencia de la póliza
Para:        definir el período de cobertura del seguro

Prioridad:   Alta
Estimación:  S
Dependencias: HU-01
Capa:        Ambas
```

#### Criterios de Aceptación — HU-03

**Happy Path**
```gherkin
CRITERIO-3.1: Configuración válida de fechas de vigencia
  Dado que:  el Ejecutivo de Cuenta está en /quotes/{folio}/general-info
  Cuando:    selecciona fecha de inicio = 2026-05-01 y fecha de fin = 2026-08-01
  Entonces:  el frontend calcula automáticamente cantidad de días = 92
  Y:         la SPA muestra "Vigencia: 92 días"
  Y:         no muestra error de validación
```

**Error Path**
```gherkin
CRITERIO-3.2: Fecha de inicio anterior a la fecha actual
  Dado que:  el Ejecutivo intenta guardar con fecha de inicio = 2026-04-10 (anterior a hoy: 2026-04-19)
  Cuando:    plataforma-danos-back valida fechas de vigencia
  Entonces:  responde HTTP 400 con detail "Fecha de inicio no puede ser anterior a la fecha actual"
  Y:         no modifica el agregado
```

**Edge Case**
```gherkin
CRITERIO-3.3: Período de vigencia menor a 30 días
  Dado que:  el Ejecutivo configura fecha inicio = 2026-05-01 y fin = 2026-05-10
  Cuando:    plataforma-danos-back calcula la diferencia (9 días)
  Entonces:  responde HTTP 400 con detail "Vigencia debe ser mínimo 30 días"
  Y:         la SPA muestra alerta y deshabilita botón "Guardar"
```

---

#### HU-04: Guardar sección de datos generales y transicionar estado

```
Como:        Ejecutivo de Cuenta autenticado
Quiero:      guardar todos los datos generales del asegurado en una operación atómica
Para:        avanzar la cotización de estado BORRADOR a EN_PROCESO

Prioridad:   Alta
Estimación:  M
Dependencias: HU-01, HU-02, HU-03
Capa:        Ambas
```

#### Criterios de Aceptación — HU-04

**Happy Path**
```gherkin
CRITERIO-4.1: Guardado exitoso y transición de estado
  Dado que:  el Ejecutivo de Cuenta ha completado y validado todos los campos
  Y:         hace clic en "Guardar Sección"
  Cuando:    plataforma-danos-back recibe PATCH /api/v1/cotizaciones/{numero_folio}/datos-generales
  Entonces:  actualiza atomicamente: datos_asegurado, agente_id, vigencia
  Y:         incrementa version de 1 a 2
  Y:         transiciona estado_cotizacion de BORRADOR a EN_PROCESO
  Y:         responde HTTP 200 con documento actualizado
  Y:         la SPA recibe cambio de estado y muestra "EN_PROCESO" en el header
```

**Error Path**
```gherkin
CRITERIO-4.2: Conflicto de concurrencia optimista
  Dado que:  el Ejecutivo A abre la cotización con version = 1
  Y:         el Ejecutivo B modifica y guarda la misma sección, incrementando version a 2
  Y:         el Ejecutivo A intenta guardar sus cambios
  Cuando:    plataforma-danos-back recibe PATCH con version = 1 pero documento tiene version = 2
  Entonces:  responde HTTP 409 Conflict con detail "Versión del documento no coincide. La cotización fue modificada por otro usuario"
  Y:         la SPA muestra modal advirtiendo sobrescritura concurrente
  Y:         ofrece opción de "Recargar" para obtener versión más reciente
```

**Edge Case**
```gherkin
CRITERIO-4.3: Reintento exitoso tras fallo temporal
  Dado que:  el Ejecutivo intenta guardar pero plataforma-danos-back devuelve timeout
  Cuando:    la SPA reintenta la solicitud con exponential backoff
  Entonces:  la segunda solicitud es exitosa (mismos datos, mismo version)
  Y:         la SPA no muestra erro al usuario, solo indicador de "Guardando..."
  Y:         transiciona a vista de la siguiente sección (si aplica)
```

---

### Reglas de Negocio

1. **Identificación fiscal colombiana**: Persona natural debe ingresar Cédula de Ciudadanía (8–10 dígitos numéricos). Persona jurídica debe ingresar NIT (9 dígitos numéricos, sin dígito de verificación). El campo `tipo_identificacion` determina qué validación aplicar (`CEDULA` | `NIT`). Validación DEBE realizarse en backend con mensaje claro.

2. **Fecha de inicio de vigencia**: No puede ser anterior a la fecha actual (timezone UTC). El frontend debe deshabilitar fechas pasadas en el selector.

3. **Período mínimo de vigencia**: Mínimo 30 días entre fecha inicio y fecha fin (ambas inclusive). Backend rechaza con HTTP 400 si no se cumple.

4. **Existencia de agente**: El agente seleccionado DEBE existir en catálogo de `plataforma-core-ohs`. Backend consulta `GET /v1/agents` internamente o mantiene cache actualizado. Si no existe, responde HTTP 400.

5. **Control de concurrencia optimista**: El campo `version` del documento se envía en el request y se compara con el documento persistido. Si no coincide, responde HTTP 409. Incrementar `version` en +1 al guardar exitosamente.

6. **Transición de estado atómica**: `BORRADOR` → `EN_PROCESO` ocurre en la misma operación PATCH que guarda datos generales. No hay operación intermedia.

7. **Usuarios y auditoría**: El campo `usuario_modifico` se actualiza con el `sub` claim del JWT del Ejecutivo que hace el PATCH.

8. **Timestamps**: `fecha_ultima_actualizacion` se regenera en UTC con `datetime.utcnow()` en cada PATCH exitoso.

9. **Normalización de identificación (frontend)**: La SPA DEBE normalizar el número de identificación antes de envío (trim + eliminar caracteres no numéricos como guiones o espacios) para garantizar consistencia.

10. **Disponibilidad de catálogo**: Si `plataforma-core-ohs` no está disponible, la SPA muestra error pero permite al usuario retomar después. No bloquea navegación a otras secciones (lazy load).

---

## 2. DISEÑO

### Modelos de Datos

#### Entidades afectadas

| Entidad | Almacén | Cambios | Descripción |
|---------|---------|---------|-------------|
| `cotizaciones` | tabla PostgreSQL en `plataforma-danos-back` | modificada | Se extiende con JSONB `datos_asegurado`, columnas `agente_id`, `vigencia_inicio`, `vigencia_fin` |
| `agents` | tabla PostgreSQL en `plataforma-core-ohs` | consulta | Catálogo de agentes; solo lectura para esta épica |

#### Extensión de tabla `cotizaciones` (PostgreSQL)
```sql
-- Columnas ya existentes (SPEC-002):
-- id UUID, numero_folio VARCHAR(20), estado_cotizacion VARCHAR(20), version INTEGER, etc.

-- Nuevas columnas a agregar en migración V7:
ALTER TABLE cotizaciones ADD COLUMN agente_id UUID;
ALTER TABLE cotizaciones ADD COLUMN vigencia_inicio DATE;
ALTER TABLE cotizaciones ADD COLUMN vigencia_fin DATE;
ALTER TABLE cotizaciones ADD COLUMN datos_asegurado JSONB;

-- El campo datos_asegurado estructura JSONB:
-- { 
--   "nombre_asegurado": "...",
--   "tipo_identificacion": "NIT" | "CEDULA",
--   "numero_identificacion": "900123456",
--   "domicilio": "..."
-- }

CREATE INDEX idx_cotizaciones_agente ON cotizaciones(agente_id);
```

#### Domain Models — Value Objects (hexagonal)

**NIT.java** — Value Object con validación colombiana:
```java
package com.sofka.cotizador.domain.model.vo;

public record NIT(String value) {
    public NIT {
        if (value == null || !value.matches("\\d{9}")) {
            throw new IllegalArgumentException("NIT debe tener 9 dígitos");
        }
    }
}
```

**CedulaCiudadania.java** — Value Object:
```java
public record CedulaCiudadania(String value) {
    public CedulaCiudadania {
        if (value == null || !value.matches("\\d{8,10}")) {
            throw new IllegalArgumentException("Cédula debe tener entre 8 y 10 dígitos");
        }
    }
}
```

**TipoIdentificacion.java** — Enum:
```java
public enum TipoIdentificacion {
    CEDULA, NIT
}
```

**DatosAsegurado.java** — Sub-agregado:
```java
public record DatosAsegurado(
    String nombreAsegurado,
    TipoIdentificacion tipoIdentificacion,
    String numeroIdentificacion,  // número limpio (solo dígitos)
    String domicilio
) {
    public DatosAsegurado {
        // validación en dominio
        if (nombreAsegurado == null || nombreAsegurado.length() < 3 || nombreAsegurado.length() > 200) {
            throw new IllegalArgumentException("Nombre debe tener entre 3 y 200 caracteres");
        }
        // TipoIdentificacion y número se validan según tipo en el service
    }
}
```

**Vigencia.java** — Sub-agregado:
```java
public record Vigencia(
    LocalDate fechaInicio,
    LocalDate fechaFin,
    Integer diasCobertura  // calculado = (fechaFin - fechaInicio).getDays()
) {
    public Vigencia {
        if (diasCobertura != null && diasCobertura < 30) {
            throw new IllegalArgumentException("Vigencia debe ser mínimo 30 días");
        }
    }
}
```

#### JPA Entity Extension — `CotizacionEntity.java`
```java
@Entity
@Table(name = "cotizaciones")
public class CotizacionEntity {
    // Campos heredados de SPEC-002...
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agente_id", referencedColumnName = "id")
    private AgentEntity agente;

    @Column(name = "vigencia_inicio")
    private LocalDate vigenciaInicio;

    @Column(name = "vigencia_fin")
    private LocalDate vigenciaFin;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "datos_asegurado", columnDefinition = "jsonb")
    private DatosAseguradoDoc datosAsegurado;
    
    // getters/setters
}
```

#### JSONB Document Types (para serialización con Jackson)
```java
public record DatosAseguradoDoc(
    String nombreAsegurado,
    String tipoIdentificacion,
    String numeroIdentificacion,
    String domicilio
) {}

public record VigenciaDoc(
    LocalDate fechaInicio,
    LocalDate fechaFin,
    Integer diasCobertura
) {}
```

#### Request/Response DTOs (Java records)
```java
// Request
public record DatosGeneralesRequest(
    @NotBlank String nombreAsegurado,
    @NotBlank String tipoIdentificacion,
    @NotBlank String numeroIdentificacion,
    @NotBlank String domicilio,
    @NotBlank String agenteId,
    @NotNull LocalDate fechaInicio,
    @NotNull LocalDate fechaFin,
    @NotNull Integer version  // para optimistic locking
) {}

// Response
public record DatosGeneralesResponse(
    String numeroFolio,
    String estadoCotizacion,
    Integer version,
    DatosAseguradoDoc datosAsegurado,
    String agenteId,
    VigenciaDoc vigencia,
    String usuarioModifico,
    Instant fechaCreacion,
    Instant fechaUltimaActualizacion
) {}
```

#### Índices / Constraints

- `cotizaciones`: índice único en `numero_folio` (heredado de SPEC-002).
- `cotizaciones`: índice compuesto `(usuario_modifico, estado_cotizacion DESC, updated_at DESC)` para búsquedas por usuario/estado.
- `cotizaciones`: índice en `agente_id` para validar relación rápidamente.
- `agents` (plataforma-core-ohs): PK en `id`, índice en `activo` para filtrar agentes activos.

---

### API Endpoints

#### plataforma-core-ohs

##### GET /v1/agents
- **Descripción**: Lista catálogo de agentes disponibles (solo lectura). Frontend y backend pueden consumir.
- **Auth requerida**: sí (JWT Bearer token).
- **Query Parameters** (opcionales):
  - `activo` (boolean): filtrar solo agentes activos (default true)
- **Response 200**:
  ```json
  {
    "data": [
      {
        "id": "550e8400-e29b-41d4-a716-446655440000",
        "nombre": "Carlos Rueda",
        "email": "crueda@seguros.co",
        "region": "Bogotá D.C.",
        "activo": true
      },
      {
        "id": "6ba7b810-9dad-11d1-80b4-00c04fd430c8",
        "nombre": "Ana Ospina",
        "email": "aospina@seguros.co",
        "region": "Medellín",
        "activo": true
      }
    ]
  }
  ```
- **Response 401**: token ausente o inválido.
- **Response 503**: servicio no disponible.

**Implementación Backend (Java):**
```java
@GetMapping("/v1/agents")
@PreAuthorize("hasRole('EJECUTIVO_CUENTA')")
public ResponseEntity<AgentListResponse> listarAgentes(
        @RequestParam(defaultValue = "true") boolean activo) {
    List<AgentResponse> agents = agentService.findActivos();
    return ResponseEntity.ok(new AgentListResponse(agents));
}
```

---

#### plataforma-danos-back

##### PATCH /api/v1/cotizaciones/{numero_folio}/datos-generales
- **Descripción**: Actualiza datos generales del asegurado, agente responsable y vigencia. Transiciona estado `BORRADOR` → `EN_PROCESO`, incrementa `version`. Control optimista con versionado.
- **Auth requerida**: sí (JWT Bearer token con `ROLE_EJECUTIVO_CUENTA`).
- **Path Parameter**:
  - `numero_folio` (string): PK del agregado de cotización (e.g., `COT-000123`).
- **Request Body**:
  ```json
  {
    "nombreAsegurado": "Inversiones Andinas S.A.S.",
    "tipoIdentificacion": "NIT",
    "numeroIdentificacion": "900123456",
    "domicilio": "Calle 72 No. 10-34, Piso 3, Bogotá D.C., Cundinamarca",
    "agenteId": "550e8400-e29b-41d4-a716-446655440000",
    "fechaInicio": "2026-05-01",
    "fechaFin": "2026-08-01",
    "version": 1
  }
  ```
- **Response 200** (éxito):
  ```json
  {
    "numeroFolio": "COT-000123",
    "estadoCotizacion": "EN_PROCESO",
    "version": 2,
    "datosAsegurado": {
      "nombreAsegurado": "Inversiones Andinas S.A.S.",
      "tipoIdentificacion": "NIT",
      "numeroIdentificacion": "900123456",
      "domicilio": "Calle 72 No. 10-34, Piso 3, Bogotá D.C., Cundinamarca"
    },
    "agenteId": "550e8400-e29b-41d4-a716-446655440000",
    "vigencia": {
      "fechaInicio": "2026-05-01",
      "fechaFin": "2026-08-01",
      "diasCobertura": 92
    },
    "usuarioModifico": "sub-jwt-ejecutivo",
    "fechaCreacion": "2026-04-19T14:30:00Z",
    "fechaUltimaActualizacion": "2026-04-19T15:45:30Z"
  }
  ```

- **Response 400** (validación fallida):
  ```json
  {
    "type": "about:blank",
    "status": 400,
    "detail": "Cédula debe tener entre 8 y 10 dígitos",
    "instance": "/api/v1/cotizaciones/COT-000123/datos-generales"
  }
  ```
  Posibles valores de `detail`:
  - `"NIT debe tener 9 dígitos"` — formato incorrecto
  - `"Cédula debe tener entre 8 y 10 dígitos"` — formato incorrecto
  - `"tipo_identificacion debe ser CEDULA o NIT"` — valor inválido
  - `"Fecha de inicio no puede ser anterior a la fecha actual"` — fechaInicio < hoy
  - `"Vigencia debe ser mínimo 30 días"` — (fechaFin - fechaInicio) < 30 días
  - `"Agente no existe en catálogo"` — agenteId no existe en core-ohs
  - `"Nombre del asegurado debe tener entre 3 y 200 caracteres"` — validación de largo
  - `"Domicilio debe tener entre 10 y 500 caracteres"` — validación de largo

- **Response 401**: token ausente, inválido o rol insuficiente.
- **Response 404**: cotización con `numero_folio` no encontrada.
- **Response 409** (conflicto de versión — optimistic locking):
  ```json
  {
    "type": "about:blank",
    "status": 409,
    "detail": "Versión del documento no coincide. La cotización fue modificada por otro usuario. Recargue e intente de nuevo.",
    "instance": "/api/v1/cotizaciones/COT-000123/datos-generales"
  }
  ```

- **Response 503**: plataforma-core-ohs no disponible para validación de agentes.

**Implementación Backend (Java):**
```java
@PatchMapping("/api/v1/cotizaciones/{numeroFolio}/datos-generales")
@PreAuthorize("hasRole('EJECUTIVO_CUENTA')")
public ResponseEntity<DatosGeneralesResponse> guardarDatosGenerales(
        @PathVariable String numeroFolio,
        @Valid @RequestBody DatosGeneralesRequest request,
        Authentication auth) {
    
    String uid = ((JwtPrincipal) auth.getPrincipal()).getUid();
    
    DatosGeneralesResponse response = guardarDatosGeneralesUseCase.execute(
        new GuardarDatosGeneralesCommand(
            numeroFolio, 
            request.nombreAsegurado(),
            request.tipoIdentificacion(),
            request.numeroIdentificacion(),
            request.domicilio(),
            request.agenteId(),
            request.fechaInicio(),
            request.fechaFin(),
            request.version(),
            uid
        ));
    
    return ResponseEntity.ok(response);
}
```

**Validaciones en Backend (secuencia):**
1. **Version mismatch**: Si `request.version()` != `documento.version`, responder 409 inmediatamente (sin procesar otros campos).
2. **Identificación**: Validar formato según `tipoIdentificacion`:
   - Si `NIT`: debe ser 9 dígitos exactos
   - Si `CEDULA`: debe ser 8-10 dígitos
   - Si formato incorrecto, responder 400
3. **Agente**: Consultar `GET /v1/agents` de plataforma-core-ohs; si `agenteId` no existe, responder 400.
4. **Fechas**:
   - `fechaInicio` no puede ser anterior a hoy (en UTC)
   - `fechaFin` debe ser > `fechaInicio`
   - Diferencia entre fechas debe ser >= 30 días
   - Si falla, responder 400 con detail descriptivo
5. **Nombre y Domicilio**: longitud según reglas del domain model.
6. Si todas las validaciones pasan, actualizar atomicamente:
   - Incrementar `version` en +1
   - Transicionar `estadoCotizacion` de `BORRADOR` a `EN_PROCESO`
   - Setear `usuarioModifico` con `sub` claim del JWT
   - Actualizar `fechaUltimaActualizacion` en UTC
7. Responder 200 con documento actualizado.

---

### Diseño Frontend

#### Componentes nuevos (Angular standalone components)

| Componente | Archivo | Input / Output | Descripción |
|------------|---------|------------------|-------------|
| `DatosGeneralesFormComponent` | `src/app/ui/general-info/components/datos-generales-form.component.ts` | `@Input() cotizacion`, `@Output() onSave` | Formulario reactivo con 3 secciones: datos asegurado, agente, vigencia |
| `AgenteSelectComponent` | `src/app/ui/general-info/components/agente-select.component.ts` | `@Input() value`, `@Output() onChange` | Dropdown dumb con búsqueda (smart parent lazy-loads) |
| `VigenciaSectionComponent` | `src/app/ui/general-info/components/vigencia-section.component.ts` | `@Input() value`, `@Output() onChange` | Date pickers + cálculo automático de días |
| `ConflictModalComponent` | `src/app/ui/shared/components/conflict-modal.component.ts` | `@Input() isOpen`, `@Output() onReload`, `@Output() onCancel` | Modal para conflicto 409 |

#### Páginas nuevas

| Página | Archivo | Ruta | Protegida |
|--------|---------|------|-----------|
| `GeneralInfoPage` | `src/app/ui/general-info/pages/general-info.page.ts` | `/quotes/:folio/general-info` | sí (authGuard) |

#### Signals y Computed State

| Señal / Computed | Ubicación | Tipo | Descripción |
|------|---------|---------|-------------|
| `datosGeneralesForm$` | `GeneralInfoPage` (local) | signal + effects | Estado reactivo del formulario: valores, errores, loading |
| `agentes$` | `AgenteSelectComponent` (signal) | signal | Lista de agentes cargada lazy |
| `diasCobertura$` | `VigenciaSectionComponent` | computed | Cálculo automático de días (fechaFin - fechaInicio) |

#### Use Cases (application layer)

| Use Case | Archivo | Retorna | Descripción |
|---------|---------|---------|-------------|
| `GuardarDatosGeneralesUseCase` | `src/app/application/general-info/guardar-datos-generales.usecase.ts` | `Observable<DatosGeneralesResponse>` | Llamada a PATCH endpoint |
| `ListarAgentesUseCase` | `src/app/application/agentes/listar-agentes.usecase.ts` | `Observable<AgentResponse[]>` | Llamada a GET /v1/agents |
| `ObtenerCotizacionUseCase` (reutilizado de SPEC-002) | — | — | Para recargar documento en caso de 409 |

#### HTTP Repositories (infrastructure adapters)

| Repository | Archivo | Métodos |
|---------|---------|---------|
| `CotizacionHttpRepository` (extendido) | `src/app/infrastructure/cotizacion/http/cotizacion-http.repository.ts` | `guardarDatosGenerales(...)` (PATCH), `obtener(folio)` (para reload) |
| `AgentesHttpRepository` | `src/app/infrastructure/agentes/http/agentes-http.repository.ts` | `listar()` (GET /v1/agents) |

#### Page Smart Component

**GeneralInfoPage.ts** — orquestion controller:
```typescript
@Component({
  selector: 'app-general-info-page',
  standalone: true,
  imports: [DatosGeneralesFormComponent, ConflictModalComponent, CommonModule],
  templateUrl: './general-info.page.html',
  styleUrls: ['./general-info.page.css']
})
export class GeneralInfoPage implements OnInit {
  private route = inject(ActivatedRoute);
  private guardarUseCase = inject(GuardarDatosGeneralesUseCase);
  private obtenerUseCase = inject(ObtenerCotizacionUseCase);
  private router = inject(Router);
  
  numeroFolio = signal<string | null>(null);
  loading = signal(false);
  error = signal<string | null>(null);
  showConflictModal = signal(false);
  cotizacion = signal<CotizacionModel | null>(null);
  
  ngOnInit() {
    this.route.params.pipe(
      takeUntilDestroyed(),
      tap(params => this.numeroFolio.set(params['folio']))
    ).subscribe();
  }
  
  onSave(datos: DatosGeneralesRequest) {
    this.loading.set(true);
    this.guardarUseCase.execute(datos, this.numeroFolio()!).pipe(
      catchError(error => {
        if (error.status === 409) {
          this.showConflictModal.set(true);
        } else {
          this.error.set(error.error?.detail || 'Error al guardar');
        }
        return of(null);
      }),
      tap(() => {
        this.router.navigate(['/quotes', this.numeroFolio(), 'ubicaciones']);
      }),
      finalize(() => this.loading.set(false))
    ).subscribe();
  }
  
  onReloadConflict() {
    this.obtenerUseCase.execute(this.numeroFolio()!).pipe(
      tap(cot => {
        this.cotizacion.set(cot);
        this.showConflictModal.set(false);
      })
    ).subscribe();
  }
}
```

#### Componentes Dumb (input/output only)

**DatosGeneralesFormComponent** — campos con validación de cliente:
- Nombre (text, 3-200 chars)
- Tipo Identificación (select: CEDULA | NIT)
- Número Identificación (text, normalizado antes de envío)
- Domicilio (textarea, 10-500 chars)
- Agente (dropdown con búsqueda lazy)
- Fecha Inicio (date, min = hoy)
- Fecha Fin (date, min = fecha_inicio + 30 días)
- Display: "Días de cobertura" calculado en tiempo real
- Botón "Guardar" (deshabilitado mientras loading = true)

#### Interceptors y Guards

| Artefacto | Función |
|---------|---------|
| `authGuard` | Protege `/quotes/:folio/general-info` |
| `authInterceptor` | Inyecta `Authorization: Bearer <token>` |

### Arquitectura y Dependencias

- **plataforma-core-ohs**: Backend de `plataforma-danos-back` consume `GET /v1/agents`; frontend consume directamente para dropdown.
- **plataforma-danos-back**: Implementa validación NIT/Cédula (dominio), fechas, agentes, transición estado.
- **cotizador-danos-web**: Angular 19 standalone components; `GeneralInfoPage` es smart (inyecta use cases), formulario es dumb.
- **Signals**: Estado local con `signal<T>`, computed para cálculos derivados, effects para side effects.
- **RxJS**: Operadores `tap`, `catchError`, `finalize`, `takeUntilDestroyed()` para suscripciones limpias.
- Stack: Angular 19 + TypeScript 5.x + RxJS 7.x + Angular Forms (Reactive); sin dependencias adicionales.

### Notas de Implementación

- **Normalización NIT/Cédula (frontend)**: `.trim().replace(/\D/g, '')` antes de envío; backend es source of truth.
- **Cálculo diasCobertura**: `new Date(fechaFin) - new Date(fechaInicio) / (1000 * 60 * 60 * 24)` en JavaScript; backend recalcula y retorna en respuesta.
- **Lazy load agentes**: Cargar `GET /v1/agents` cuando usuario abre dropdown, no en ngOnInit (reduce tiempo de carga inicial).
- **Caché agentes**: Almacenar en signal con TTL 10 minutos (opcional, para reducir llamadas si usuario cambia valor múltiples veces).
- **Reintentos**: Implementar exponential backoff (100ms, 200ms, 400ms) solo para errores 5xx; máximo 3 reintentos.
- **Conflicto 409**: NO reintentar automáticamente. Mostrar modal con botones:
  - "Recargar": fetch documento actual y refill form con nuevos valores
  - "Cancelar": limpiar form local y permanecer en página
- **Estado transitorio**: Mientras `loading = true`, deshabilitar botón "Guardar" y mostrar spinner.
- **Validación cliente**: NIT (9 dígitos), Cédula (8-10 dígitos), fechas (fecha_inicio >= hoy, intervalo >= 30 días); backend es fuente de verdad.
- **Idioma**: Todos los mensajes en español; estructura preparada para i18n futuro.

---

## 3. LISTA DE TAREAS

> Checklist accionable para todos los agentes. Marcar cada ítem (`[x]`) al completarlo.
> El Orchestrator monitorea este checklist para determinar el progreso.

### Backend — plataforma-danos-back (Java + Spring Boot)

#### Migraciones (Flyway)
- [ ] Crear `db/migration/V7__extend_cotizaciones_table_datos_generales.sql`:
  - [ ] `ALTER TABLE cotizaciones ADD COLUMN agente_id UUID;`
  - [ ] `ALTER TABLE cotizaciones ADD COLUMN vigencia_inicio DATE;`
  - [ ] `ALTER TABLE cotizaciones ADD COLUMN vigencia_fin DATE;`
  - [ ] `ALTER TABLE cotizaciones ADD COLUMN datos_asegurado JSONB;`
  - [ ] `CREATE INDEX idx_cotizaciones_agente ON cotizaciones(agente_id);`

#### Domain Layer
- [ ] Crear `domain/model/vo/NIT.java` — record con validación 9 dígitos
- [ ] Crear `domain/model/vo/CedulaCiudadania.java` — record con validación 8-10 dígitos
- [ ] Crear `domain/model/vo/TipoIdentificacion.java` — enum `CEDULA, NIT`
- [ ] Crear `domain/model/DatosAsegurado.java` — record con subcampos: nombre, tipo, número, domicilio
- [ ] Crear `domain/model/Vigencia.java` — record con fechaInicio, fechaFin, diasCobertura
- [ ] Extender `domain/model/Cotizacion.java`:
  - [ ] Agregar métodos `setDatosAsegurado()`, `setAgente()`, `setVigencia()`
  - [ ] Método `transicionarAEnProceso()` — cambiar estado BORRADOR → EN_PROCESO
- [ ] Crear `domain/port/in/GuardarDatosGeneralesUseCase.java` — interface
- [ ] Crear `domain/port/out/AgentesRepositoryPort.java` — interface para consultar agentes
- [ ] Crear `domain/service/GuardarDatosGeneralesService.java` — implementa use case con validaciones

#### Infrastructure - Persistence Layer
- [ ] Extender `infrastructure/adapter/out/persistence/entity/CotizacionEntity.java`:
  - [ ] Agregar campos `agenteId`, `vigenciaInicio`, `vigenciaFin`
  - [ ] Agregar campo JSONB `datosAsegurado` con `@JdbcTypeCode(SqlTypes.JSON)`
- [ ] Crear `infrastructure/adapter/out/persistence/entity/AgentEntity.java` — mapeo de tabla `agents`
- [ ] Crear record `DatosAseguradoDoc.java` para serialización JSONB
- [ ] Crear record `VigenciaDoc.java` para serialización JSONB
- [ ] Extender `infrastructure/adapter/out/persistence/repository/CotizacionJpaRepository.java`:
  - [ ] Método `findByNumeroFolioAndVersion(String folio, Integer version)` — para optimistic locking
- [ ] Crear `infrastructure/adapter/out/persistence/repository/AgentJpaRepository.java` — extends `JpaRepository<AgentEntity, UUID>`
- [ ] Crear `infrastructure/adapter/out/persistence/mapper/CotizacionMapper.java` — extender con mapeos JSONB
- [ ] Extender `infrastructure/adapter/out/persistence/CotizacionJpaAdapter.java`:
  - [ ] Método `updateDatosGenerales(numeroFolio, datos, expectedVersion)` con transacción atómica

#### Infrastructure - Client Layer
- [ ] Crear `infrastructure/adapter/out/client/AgentesHttpAdapter.java` — implementa `AgentesRepositoryPort`:
  - [ ] Método `findAll()` → `GET /v1/agents` a plataforma-core-ohs
  - [ ] Caché con `@Cacheable(value = "agentes", cacheManager = "cacheManager")` TTL 1 hora
  - [ ] Reintentos con `@Retryable` (max 3 intentos, backoff exponencial)

#### Infrastructure - Web Layer
- [ ] Crear DTOs request/response:
  - [ ] `DatosGeneralesRequest.java` — record con validaciones JSR-380
  - [ ] `DatosGeneralesResponse.java` — record con todos los campos
- [ ] Extender `infrastructure/adapter/in/web/CotizacionController.java`:
  - [ ] `@PatchMapping("/api/v1/cotizaciones/{numeroFolio}/datos-generales")`
  - [ ] `@PreAuthorize("hasRole('EJECUTIVO_CUENTA')")`
  - [ ] Inyectar `GuardarDatosGeneralesUseCase`
  - [ ] Manejo de excepciones (400, 401, 404, 409, 503)

#### Application / Service Layer
- [ ] Crear `application/service/GuardarDatosGeneralesApplicationService.java`:
  - [ ] Orquestación de validaciones
  - [ ] Normalización de NIT/Cédula (trim + solo dígitos)
  - [ ] Validación de tipo y formato
  - [ ] Cálculo de `diasCobertura`
  - [ ] Consulta de agente a través de puerto
  - [ ] Delegación a repository con control de versión

#### Tests — Backend (JUnit 5 + Mockito + Spring Boot Test)

**GuardarDatosGeneralesServiceTest.java** — `@ExtendWith(MockitoExtension.class)`:
- [ ] `test_guardarDatosGenerales_conNITValido_retorna200ConVersionIncrementada()` — happy path NIT
- [ ] `test_guardarDatosGenerales_conCedulaValida_retorna200()` — happy path Cédula
- [ ] `test_guardarDatosGenerales_nitoConMenosDe9Digitos_lanzaIllegalArgumentException()` — NIT 8 dígitos
- [ ] `test_guardarDatosGenerales_cedulaConMenosDe8Digitos_lanzaIllegalArgumentException()` — Cédula 7 dígitos
- [ ] `test_guardarDatosGenerales_tipoIdentificacionInvalido_lanzaIllegalArgumentException()` — tipo != CEDULA/NIT
- [ ] `test_guardarDatosGenerales_fechaInicioPasada_lanzaIllegalArgumentException()` — fecha_inicio < hoy
- [ ] `test_guardarDatosGenerales_vigenciaMenor30Dias_lanzaIllegalArgumentException()` — vigencia < 30 días
- [ ] `test_guardarDatosGenerales_agenteNoExiste_lanzaAgentNotFoundException()` — agente_id no en catálogo
- [ ] `test_guardarDatosGenerales_versionMismatch_lanzaOptimisticLockingFailureException()` — version != documento
- [ ] `test_guardarDatosGenerales_normalizaNITConEspaciosYGuiones()` — "900 123-456" → "900123456"

**CotizacionControllerTest.java** — `@WebMvcTest(CotizacionController.class)`:
- [ ] `test_patchDatosGenerales_conDatosValidos_retorna200()` — happy path
- [ ] `test_patchDatosGenerales_sinToken_retorna401()` — auth required
- [ ] `test_patchDatosGenerales_folioNoExiste_retorna404()` — not found
- [ ] `test_patchDatosGenerales_versionMismatch_retorna409()` — optimistic locking
- [ ] `test_patchDatosGenerales_nitInvalido_retorna400()` — bad request
- [ ] `test_patchDatosGenerales_coreOhsNoDisponible_retorna503()` — external service unavailable

**GuardarDatosGeneralesJpaAdapterTest.java** — `@DataJpaTest`:
- [ ] `test_updateDatosGenerales_actualizaAtomicamente()` — verificar transacción
- [ ] `test_updateDatosGenerales_incrementaVersion()` — @Version automático
- [ ] `test_updateDatosGenerales_versionMismatch_noActualiza()` — optimistic locking

**AgentesHttpAdapterTest.java** — `@ExtendWith(MockitoExtension.class)`:
- [ ] `test_findAll_conTokenValido_retornaListaAgentes()` — happy path
- [ ] `test_findAll_timeout_reintentaYEventualmenteFalla()` — retry policy
- [ ] `test_findAll_enProximaLlamada_usaCacheYNoLlamaSuServidor()` — caching

### Backend — plataforma-core-ohs (Java + Spring Boot)

#### Migraciones (Flyway) — si no existe tabla agents
- [ ] Crear `db/migration/V4__create_agents_table.sql`:
  ```sql
  CREATE TABLE agents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nombre VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    region VARCHAR(100),
    activo BOOLEAN DEFAULT true,
    created_at TIMESTAMPTZ DEFAULT NOW()
  );
  CREATE INDEX idx_agents_activo ON agents(activo);
  ```

#### Domain Layer
- [ ] Validar/crear `domain/model/Agente.java` — aggregate simple

#### Infrastructure - Persistence Layer
- [ ] Validar/crear `infrastructure/adapter/out/persistence/entity/AgentEntity.java` — `@Entity`
- [ ] Validar/crear `infrastructure/adapter/out/persistence/repository/AgentJpaRepository.java`
- [ ] Crear `infrastructure/adapter/out/persistence/AgentJpaAdapter.java`

#### Infrastructure - Web Layer
- [ ] Crear `infrastructure/adapter/in/web/dto/AgentResponse.java` — record
- [ ] Crear/validar `infrastructure/adapter/in/web/AgentController.java`:
  - [ ] `@GetMapping("/v1/agents")`
  - [ ] `@PreAuthorize("hasRole('EJECUTIVO_CUENTA')")`

#### Data Seeding
- [ ] Crear `src/main/resources/data/agents-seed.sql` — fixtures de 5+ agentes con datos realistas

#### Tests — Backend (plataforma-core-ohs)
- [ ] `AgentControllerTest.java` — `@WebMvcTest(AgentController.class)`:
  - [ ] `test_getAgents_conTokenValido_retorna200ConListaAgentes()`
  - [ ] `test_getAgents_sinToken_retorna401()`
  - [ ] `test_getAgents_listaVacia_retorna200ConDataEmpty()` — edge case

### Frontend — cotizador-danos-web (Angular 19 + TypeScript)

#### Domain Layer
- [ ] Crear `src/app/domain/general-info/model/datos-generales.model.ts`:
  - [ ] Interface `DatosGeneralesModel`
  - [ ] Interface `AgentModel`
  - [ ] Enum `TipoIdentificacion`

#### Application Layer
- [ ] Crear `src/app/application/general-info/guardar-datos-generales.usecase.ts` — `@Injectable()`
- [ ] Crear `src/app/application/agentes/listar-agentes.usecase.ts` — `@Injectable()`

#### Infrastructure Layer
- [ ] Extender `CotizacionHttpRepository`:
  - [ ] Método `guardarDatosGenerales(folio: string, datos: DatosGeneralesRequest, version: number): Observable<DatosGeneralesResponse>`
- [ ] Crear `AgentesHttpRepository` — `@Injectable()`:
  - [ ] Método `listar(): Observable<AgentModel[]>`

#### UI Layer — Components

**general-info.page.ts** — smart page:
- [ ] Crear archivo principal
- [ ] Inyectar use cases y router
- [ ] `ngOnInit()` → extraer `folio` de route params
- [ ] Signal `loading`, `error`, `showConflictModal`
- [ ] Método `onSave(datos)` — llamar use case, manejar errores (409 → modal, otros → error display)
- [ ] Método `onReloadConflict()` — refetch documento

**datos-generales-form.component.ts** — dumb form:
- [ ] FormGroup reactivo con campos: nombreAsegurado, tipoIdentificacion, numeroIdentificacion, domicilio, agenteId, fechaInicio, fechaFin
- [ ] Validators personalizados para NIT (9 dígitos), Cédula (8-10 dígitos)
- [ ] Inyectar `AgenteSelectComponent`
- [ ] Inyectar `VigenciaSectionComponent`
- [ ] Botón "Guardar" deshabilitado si form.invalid o loading
- [ ] `@Output() onSave: EventEmitter<DatosGeneralesRequest>`

**agente-select.component.ts** — dropdown dumb:
- [ ] `@Input() value: string`
- [ ] `@Output() onChange: EventEmitter<string>`
- [ ] `@Input() loading: boolean`
- [ ] `@Input() error: string`
- [ ] Renderizar `<select>` o `<ng-select>` con opciones

**vigencia-section.component.ts** — date picker section dumb:
- [ ] `@Input() fechaInicio: Date`
- [ ] `@Input() fechaFin: Date`
- [ ] `@Output() onFechasChange: EventEmitter<{inicio, fin}>`
- [ ] `diasCobertura = computed(() => this.calcularDias())` — cálculo automático
- [ ] Warning si diasCobertura < 30
- [ ] Date picker desabilita fechas anteriores a hoy

**conflict-modal.component.ts** — modal dumb:
- [ ] `@Input() isOpen: boolean`
- [ ] `@Output() onReload: EventEmitter<void>`
- [ ] `@Output() onCancel: EventEmitter<void>`
- [ ] Botones "Recargar" y "Cancelar"

#### UI Layer — Styling
- [ ] Crear `.css` para cada componente (o usar global CSS Module)
- [ ] Validación visual en campos (error rojo, border rojo)
- [ ] Spinner/loader en botón "Guardar"
- [ ] Modal backdrop + overlay

#### Tests — Frontend (Jest + TestBed + @testing-library/angular)

**general-info.page.spec.ts**:
- [ ] `should render form on load`
- [ ] `should call guardarDatosGeneralesUseCase.execute on form submit`
- [ ] `should show error message on 400 validation error`
- [ ] `should show conflict modal on 409`
- [ ] `should navigate to next section on success`
- [ ] `should block access without auth`

**datos-generales-form.component.spec.ts**:
- [ ] `should validate NIT format (9 dígitos)`
- [ ] `should validate Cédula format (8-10 dígitos)`
- [ ] `should emit onSave on submit`
- [ ] `should disable submit button if form invalid`
- [ ] `should normalize input: trim + remove non-digits`

**agente-select.component.spec.ts**:
- [ ] `should render dropdown with options from @Input`
- [ ] `should emit onChange when selection changes`
- [ ] `should show loading state`

**vigencia-section.component.spec.ts**:
- [ ] `should compute diasCobertura automatically`
- [ ] `should disable dates before today`
- [ ] `should show warning if vigencia < 30`

**guardar-datos-generales.usecase.spec.ts**:
- [ ] `should call repository.guardarDatosGenerales with correct params`

**agentes-http.repository.spec.ts**:
- [ ] `should call GET /v1/agents`
- [ ] `should map response to AgentModel[]`

### Integration Tests (E2E simulation)

#### Backend E2E
- [ ] `test_flujo_completo_spec002_spec003.java`:
  - [ ] Crear cotización SPEC-002 → respuesta 201 con folio BORRADOR
  - [ ] PATCH /datos-generales con datos válidos → respuesta 200, estado EN_PROCESO, version = 2
  - [ ] Verificar idempotencia: mismo folio + version 2 → no se puede actualizar
  - [ ] Verificar campos persistidos en BD

#### Frontend Integration
- [ ] Flujo completo: crear cotización → navegar a general-info → llenar form → guardar → navegar a siguiente sección
- [ ] Simular error 409 (dos navegadores) → modal appears → reload → form refills

### QA / Testing Strategy

- [ ] Ejecutar skill `/gherkin-case-generator` para HU-01 a HU-04 → expandir edge cases
- [ ] Ejecutar skill `/risk-identifier` → ASD classification (NIT/Cédula validation, optimistic locking, agent catalog availability)
- [ ] Cobertura test mínimo 80% en domain + service layers
- [ ] E2E: crear cotización (SPEC-002) → estado BORRADOR, version = 1
- [ ] E2E: guardar datos generales (SPEC-003) → estado EN_PROCESO, version = 2
- [ ] E2E: segundo intento con version = 1 → respuesta 409 + modal
- [ ] E2E: reload en modal → fetch documento nuevo (version = 2) → form refills
- [ ] Performance: tiempo de respuesta PATCH < 500ms
- [ ] Catálogo: verificar caché de agentes (TTL 1 hora)
- [ ] Normalización: enviar "900 123-456" → backend recibe "900123456"
- [ ] Timestamps: verificar UTC en respuestas
- [ ] Actualizar spec: `status: IMPLEMENTED` al completar todos los items

---

## Roadmap de Épicas Relacionadas

- **SPEC-002**: Gestión de Folio de Cotización — crea folio en estado BORRADOR
- **SPEC-003** *(esta épica)*: Datos Generales del Asegurado — transiciona a EN_PROCESO
- **SPEC-004**: Datos Técnicos y Ubicaciones *(futura)* — completa información técnica, posible transición a CALCULADA
- **SPEC-005** *(futura)*: Términos y Condiciones — firma digital y finalización
- **SPEC-006** *(futura)*: Generación de Cotización — cálculo de prima y propuesta final
