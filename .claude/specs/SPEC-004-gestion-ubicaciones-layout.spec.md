---
id: SPEC-004
status: IMPLEMENTED
feature: gestion-ubicaciones-layout
created: 2026-04-19
updated: 2026-04-20
country: Colombia
author: spec-generator
version: "2.0"
related-specs: [SPEC-002, SPEC-003, SPEC-005]
---

# Spec: Gestión de Ubicaciones en el Layout de Cotización

> **Estado:** `DRAFT` → aprobar con `status: APPROVED` antes de iniciar implementación.
> **Ciclo de vida:** DRAFT → APPROVED → IN_PROGRESS → IMPLEMENTED → DEPRECATED

---

## 1. REQUERIMIENTOS

### Descripción
Esta épica cubre la tercera pantalla del flujo de cotización en `/quotes/{folio}/locations`. El Ejecutivo de Cuenta gestiona una grilla de ubicaciones asegurables dentro de la cotización. Cada ubicación requiere descripción, dirección y código postal. Al ingresar un código postal colombiano válido, el sistema consulta `plataforma-core-ohs` para obtener el nivel de zona técnica (CAT/FHM). Las ubicaciones incompletas generan alertas visibles pero no bloquean el flujo. El botón "Calcular" solo se habilita cuando existe al menos una ubicación válida completa.

### Requerimiento de Negocio
El Ejecutivo de Cuenta necesita agregar, editar y eliminar ubicaciones asegurables en una cotización de daños. Cada ubicación debe validar su código postal contra el catálogo de `plataforma-core-ohs` para obtener automáticamente el nivel de riesgo geográfico. El sistema debe alertar sobre ubicaciones incompletas sin bloquear el avance. Una cotización requiere al menos una ubicación válida para proceder al cálculo de prima.

### Historias de Usuario

#### HU-01: Agregar una nueva ubicación al layout de la cotización

```
Como:        Ejecutivo de Cuenta autenticado en el flujo de cotización
Quiero:      agregar una nueva ubicación asegurable con descripción y código postal
Para:        incluir múltiples ubicaciones en la cotización de daños

Prioridad:   Alta
Estimación:  M
Dependencias: SPEC-002 (folio de cotización debe existir)
Capa:        Ambas
```

#### Criterios de Aceptación — HU-01

**Happy Path**
```gherkin
CRITERIO-1.1: Creación exitosa de ubicación con validación de código postal
  Dado que:  el Ejecutivo de Cuenta está en /quotes/{folio}/locations
  Cuando:    completa los campos descripcion_ubicacion y codigo_postal con valores válidos
  Y:         hace clic en "Agregar Ubicación"
  Entonces:  el sistema valida el código postal contra plataforma-core-ohs
  Y:         obtiene zona.tipo (CAT/FHM) y zona.nivel (ZONA_1/ZONA_2/ZONA_3) de forma automática
  Y:         persiste la ubicación en el backend con estado completado
  Y:         la SPA muestra la ubicación en la grilla con descripción y nivel de riesgo
  Y:         limpia el formulario para agregar otra ubicación
```

**Error Path**
```gherkin
CRITERIO-1.2: Fallo al validar código postal inexistente
  Dado que:  el Ejecutivo de Cuenta ingresa un código postal que no existe en Colombia
  Cuando:    hace clic en "Agregar Ubicación"
  Entonces:  plataforma-danos-back responde HTTP 400 con detail descriptivo
  Y:         la SPA muestra error en línea sin cerrar el formulario
  Y:         no se crea ninguna ubicación
```

```gherkin
CRITERIO-1.3: Fallo al obtener nivel de zona desde core-ohs
  Dado que:  el código postal es válido pero plataforma-core-ohs no responde
  Cuando:    el sistema intenta resolver el nivel_zona
  Entonces:  plataforma-danos-back responde HTTP 503
  Y:         la SPA muestra mensaje de indisponibilidad temporal
  Y:         la ubicación NO se persiste
```

**Edge Case**
```gherkin
CRITERIO-1.4: Agregar ubicación con descripción muy larga
  Dado que:  el Ejecutivo de Cuenta intenta ingresar una descripción de más de 255 caracteres
  Cuando:    hace clic en "Agregar Ubicación"
  Entonces:  el campo muestra validación de cliente (max 255 caracteres)
  Y:         el envío al backend está bloqueado hasta que se cumpla la restricción
```

---

#### HU-02: Validar código postal y obtener nivel de zona técnica desde plataforma-core-ohs

```
Como:        Sistema de cotización
Quiero:      resolver automáticamente el nivel_zona consultando plataforma-core-ohs
Para:        enriquecer los datos de ubicación con información de riesgo geográfico

Prioridad:   Alta
Estimación:  M
Dependencias: HU-01
Capa:        Backend
```

#### Criterios de Aceptación — HU-02

**Happy Path**
```gherkin
CRITERIO-2.1: Resolución exitosa de nivel de zona para código postal válido
  Dado que:  una ubicación es creada con codigo_postal "110111" (Bogotá)
  Cuando:    plataforma-danos-back invoca GET /v1/zip-codes/06500 en plataforma-core-ohs
  Entonces:  plataforma-core-ohs retorna HTTP 200 con nivel_zona, colonia y municipio
  Y:         la ubicación se persiste con nivel_zona enriquecido
  Y:         el backend retorna la ubicación creada con datos completos
```

**Error Path**
```gherkin
CRITERIO-2.2: Código postal no encontrado en el catálogo
  Dado que:  el usuario ingresa un código postal que no existe en el catálogo de Colombia
  Cuando:    plataforma-core-ohs evalúa la consulta
  Entonces:  plataforma-core-ohs responde HTTP 404
  Y:         plataforma-danos-back traduce esto a HTTP 400 con detail "Código postal inválido"
  Y:         la ubicación NO se crea en la base de datos
```

```gherkin
CRITERIO-2.3: Indisponibilidad de plataforma-core-ohs
  Dado que:  plataforma-core-ohs está temporalmente no disponible
  Cuando:    plataforma-danos-back intenta resolver el nivel_zona
  Entonces:  plataforma-danos-back responde HTTP 503 con detail descriptivo
  Y:         NO se crea una ubicación sin nivel_zona resuelto
```

**Edge Case**
```gherkin
CRITERIO-2.4: Código postal con formato parcialmente válido (ej. "065" en lugar de "06500")
  Dado que:  el usuario ingresa un código postal incompleto
  Cuando:    el sistema intenta validar
  Entonces:  validación de cliente rechaza el formato (6 dígitos obligatorios)
  Y:         no se realiza consulta a plataforma-core-ohs
```

---

#### HU-03: Editar datos de una ubicación existente en el layout

```
Como:        Ejecutivo de Cuenta autenticado en el flujo de cotización
Quiero:      editar descripción o código postal de una ubicación ya agregada
Para:        corregir datos sin perder otras ubicaciones o la cotización

Prioridad:   Alta
Estimación:  M
Dependencias: HU-01
Capa:        Ambas
```

#### Criterios de Aceptación — HU-03

**Happy Path**
```gherkin
CRITERIO-3.1: Edición exitosa de ubicación con revalidación de código postal
  Dado que:  existe una ubicación con descripcion_ubicacion="Local A" y codigo_postal="06500"
  Cuando:    el Ejecutivo de Cuenta edita el codigo_postal a "28001" (otro válido)
  Y:         hace clic en "Guardar Cambios"
  Entonces:  el sistema revalida el nuevo código postal contra plataforma-core-ohs
  Y:         actualiza el nivel_zona con el nuevo valor
  Y:         persiste la ubicación actualizada con version incrementada (optimistic locking)
  Y:         la grilla refleja los cambios al instante
```

**Error Path**
```gherkin
CRITERIO-3.2: Conflicto de versión durante edición concurrente
  Dado que:  dos usuarios editan simultáneamente la misma ubicación
  Cuando:    el segundo intento llega al backend
  Entonces:  plataforma-danos-back responde HTTP 409 (Conflict) si la version no coincide
  Y:         la SPA muestra alerta: "La ubicación fue modificada por otro usuario. Recargando..."
  Y:         recarga los datos desde el servidor sin perder otros cambios
```

```gherkin
CRITERIO-3.3: Nuevo código postal inválido en edición
  Dado que:  se intenta cambiar el codigo_postal a un valor inexistente
  Cuando:    el sistema valida contra plataforma-core-ohs
  Entonces:  plataforma-danos-back responde HTTP 400
  Y:         la ubicación mantiene su estado anterior (no se actualiza)
  Y:         la SPA muestra error descriptivo sin cerrar el editor
```

**Edge Case**
```gherkin
CRITERIO-3.4: Edición de descripción sin cambiar código postal
  Dado que:  se edita solo la descripcion_ubicacion manteniendo el mismo codigo_postal
  Cuando:    hace clic en "Guardar Cambios"
  Entonces:  no se realiza consulta redundante a plataforma-core-ohs
  Y:         la actualización es rápida (solo cambio de descripción)
```

---

#### HU-04: Eliminar una ubicación del layout

```
Como:        Ejecutivo de Cuenta autenticado en el flujo de cotización
Quiero:      eliminar una ubicación que ya no es necesaria en la cotización
Para:        mantener el layout limpio y ajustado a la realidad del siniestro

Prioridad:   Media
Estimación:  S
Dependencias: HU-01
Capa:        Ambas
```

#### Criterios de Aceptación — HU-04

**Happy Path**
```gherkin
CRITERIO-4.1: Eliminación exitosa de ubicación
  Dado que:  la cotización tiene dos o más ubicaciones válidas
  Cuando:    el Ejecutivo de Cuenta selecciona una ubicación y hace clic en "Eliminar"
  Y:         confirma la acción en el diálogo de confirmación
  Entonces:  plataforma-danos-back elimina la ubicación de la persistencia
  Y:         la version del agregado se incrementa
  Y:         la SPA remueve la ubicación de la grilla de forma inmediata
```

**Error Path**
```gherkin
CRITERIO-4.2: Intento de eliminar última ubicación cuando la cotización está EN_PROCESO
  Dado que:  la cotización tiene una sola ubicación y su estado es EN_PROCESO
  Cuando:    el Ejecutivo de Cuenta intenta eliminarla
  Entonces:  plataforma-danos-back responde HTTP 422 (Unprocessable Entity)
  Y:         la SPA muestra alerta: "No se puede eliminar la última ubicación en cotizaciones en proceso"
  Y:         el botón "Eliminar" permanece deshabilitado en la UI
```

```gherkin
CRITERIO-4.3: Conflicto de versión durante eliminación
  Dado que:  dos usuarios intentan eliminar simultáneamente ubicaciones de la misma cotización
  Cuando:    el segundo intento llega al backend
  Entonces:  plataforma-danos-back responde HTTP 409 si la version no coincide
  Y:         la SPA recarga el layout completo desde el servidor
```

**Edge Case**
```gherkin
CRITERIO-4.4: Eliminación de ubicación en estado BORRADOR (antes de calcular)
  Dado que:  la cotización está en BORRADOR
  Cuando:    se elimina una ubicación sin restricción de cantidad mínima
  Entonces:  la eliminación se permite (no hay restricción en BORRADOR)
  Y:         si quedó sin ubicaciones válidas, el botón "Calcular" se deshabilita
```

---

#### HU-05: Visualizar alertas de ubicaciones incompletas sin bloquear otras secciones

```
Como:        Ejecutivo de Cuenta en el flujo de cotización
Quiero:      ver alertas visuales sobre ubicaciones incompletas
Para:        saber en todo momento cuáles ubicaciones aún necesitan validación sin que esto bloquee el avance

Prioridad:   Media
Estimación:  S
Dependencias: HU-01
Capa:        Frontend
```

#### Criterios de Aceptación — HU-05

**Happy Path**
```gherkin
CRITERIO-5.1: Alerta visible para ubicaciones incompletas
  Dado que:  existe una ubicación sin codigo_postal válido o sin descripcion_ubicacion
  Cuando:    el Ejecutivo de Cuenta visualiza el layout
  Entonces:  la ubicación muestra un badge/ícono visual de "Incompleta"
  Y:         el color de alerta es naranja (warning, no rojo/error)
  Y:         no bloquea las acciones de agregar/editar/eliminar otras ubicaciones
```

**Error Path**
```gherkin
CRITERIO-5.2: Intento de calcular sin ubicaciones completas
  Dado que:  no hay ninguna ubicacion_completa en el layout
  Cuando:    el Ejecutivo de Cuenta intenta hacer clic en "Calcular"
  Entonces:  el botón está deshabilitado (disabled)
  Y:         un tooltip muestra: "Completa al menos una ubicación para calcular"
```

**Edge Case**
```gherkin
CRITERIO-5.3: Alerta desaparece al completar ubicación
  Dado que:  una ubicación muestra alerta de incompleta
  Cuando:    el usuario agrega el codigo_postal válido y guarda
  Y:         zona.tipo y zona.nivel se resuelven exitosamente
  Entonces:  la alerta desaparece al instante
  Y:         el badge de "Completa" aparece en la ubicación
```

---

#### HU-06: Capturar giro comercial de la ubicación

```
Como:        Ejecutivo de Cuenta autenticado en el flujo de cotización
Quiero:      ingresar el giro comercial y su clave de incendio para cada ubicación
Para:        permitir que el sistema consulte la tasa base de incendio correcta durante el cálculo de prima

Prioridad:   Alta
Estimación:  S
Dependencias: HU-01 (ubicación debe existir)
Capa:        Ambas
```

#### Criterios de Aceptación — HU-06

**Happy Path**
```gherkin
CRITERIO-6.1: Captura exitosa de giro comercial
  Dado que:  el Ejecutivo de Cuenta está editando o creando una ubicación
  Cuando:    ingresa giro.nombre = "Restaurante" y giro.clave_incendio = "REST01"
  Y:         hace clic en "Guardar"
  Entonces:  la ubicación persiste con giro.nombre y giro.clave_incendio almacenados
  Y:         la SPA muestra el giro en la grilla junto a la descripción de la ubicación
```

```gherkin
CRITERIO-6.2: Clave de incendio consultada exitosamente al guardar coberturas
  Dado que:  la ubicación tiene giro.clave_incendio = "REST01"
  Cuando:    el Ejecutivo guarda coberturas con Incendio seleccionada (SPEC-005)
  Entonces:  plataforma-danos-back usa giro.clave_incendio para consultar la tasa base en plataforma-core-ohs
  Y:         la tasa base se almacena correctamente en la cobertura de Incendio
```

**Error Path**
```gherkin
CRITERIO-6.3: Clave de incendio vacía bloquea guardado de ubicación
  Dado que:  el Ejecutivo deja giro.clave_incendio en blanco
  Cuando:    intenta guardar la ubicación
  Entonces:  la SPA muestra error en línea "Clave de incendio es requerida"
  Y:         el backend rechaza con HTTP 400 si se envía vacío
  Y:         la ubicación no se persiste sin giro.clave_incendio
```

```gherkin
CRITERIO-6.4: Clave de incendio inexistente en catálogo bloquea el cálculo
  Dado que:  la ubicación tiene giro.clave_incendio = "GIRO99" que no existe en core-ohs
  Cuando:    plataforma-danos-back intenta calcular la prima (SPEC-006)
  Entonces:  el cálculo falla con HTTP 422 indicando la ubicación con clave inválida
  Y:         no se actualizan las finanzas de la cotización
```

**Edge Case**
```gherkin
CRITERIO-6.5: Editar giro sin cambiar código postal
  Dado que:  el Ejecutivo edita solo giro.nombre o giro.clave_incendio de una ubicación existente
  Cuando:    hace clic en "Guardar Cambios"
  Entonces:  no se re-consulta el código postal a plataforma-core-ohs (zona ya resuelta)
  Y:         solo se actualiza el campo giro en el documento
  Y:         version del agregado se incrementa
```

---

### Reglas de Negocio

1. **Validación de Código Postal**: El código postal debe ser exactamente 6 dígitos numéricos colombianos; si no existe en el catálogo de `plataforma-core-ohs`, retornar HTTP 400 desde `plataforma-danos-back`.

2. **Requisito Mínimo de Ubicaciones Válidas**: Una cotización requiere al menos **una ubicación completa** (`descripcion_ubicacion` + `codigo_postal` válido + `zona` resuelta + `giro.clave_incendio` presente) para poder proceder al cálculo (habilitar botón "Calcular").

3. **Definición de Ubicación Completa**: Una ubicación es `ubicacion_completa` cuando cumple:
   - `descripcion_ubicacion`: no vacía, máximo 255 caracteres
   - `codigo_postal`: válido, 6 dígitos, existe en `plataforma-core-ohs`
   - `zona.tipo` y `zona.nivel`: resueltos exitosamente desde `plataforma-core-ohs`
   - `giro.nombre` y `giro.clave_incendio`: ingresados por el Ejecutivo de Cuenta

4. **Ubicaciones Incompletas No Bloquean**: Las ubicaciones incompletas generan alertas visuales pero **no impiden** la adición, edición o eliminación de otras ubicaciones.

5. **Número de Ubicaciones Sin Límite**: No hay restricción de cantidad máxima de ubicaciones por cotización; mínimo requerido para cálculo es **1 válida**.

6. **Incremento de Versión**: Cada mutación (creación, actualización, eliminación) incrementa el campo `version` del agregado `cotizacion` para control de concurrencia optimista (optimistic locking).

7. **Restricción de Eliminación**: No se puede eliminar la **última ubicación** si el `estado_cotizacion` es **EN_PROCESO** o **CALCULADA**; sí se puede en estado **BORRADOR**.

8. **Enriquecimiento Automático**: Al crear o actualizar una ubicación, si el `codigo_postal` es válido, el sistema debe **consultar obligatoriamente** `plataforma-core-ohs` para obtener `nivel_zona`, colonia y municipio; estos datos se almacenan para contexto pero no se validan adicionales.

9. **Autorización**: Solo el Ejecutivo de Cuenta autenticado (JWT Bearer con `ROLE_EJECUTIVO_CUENTA`) que es dueño de la cotización puede gestionar sus ubicaciones.

10. **Transacción de Persistencia**: La creación/actualización/eliminación de una ubicación debe garantizar que la cotización y su ubicación estén siempre en estado consistente (no hay ubicaciones huérfanas ni cotizaciones sin ubicaciones cuando se requiere).

---

## 2. DISEÑO

### Modelos de Datos (PostgreSQL JSONB)

#### Entidades afectadas
| Entidad | Tabla | Cambios | Descripción |
|---------|-------|---------|-------------|
| `Cotizacion` (JPA) | `cotizaciones` | modificada — agregar columna JSONB `ubicaciones` | Agregado Raíz con array de ubicaciones como JSONB |
| `UbicacionDoc` (DTO/Document) | JSONB dentro de `cotizaciones` | nueva | Documento embebido en `ubicaciones[]` array JSONB |

#### Entidad JPA — `CotizacionEntity` (extensión desde SPEC-002)
```java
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agente_id")
    private AgentEntity agente;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "ubicaciones", columnDefinition = "jsonb", nullable = false)
    private List<UbicacionDoc> ubicaciones = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;
    // ... más campos
}
```

#### Document DTO — `UbicacionDoc` (nueva, JSONB)
```java
// infrastructure/adapter/out/persistence/entity/UbicacionDoc.java
public class UbicacionDoc {
    public String ubicacionId;           // UUID v4
    public String descripcionUbicacion;  // 1-255 chars
    public String codigoPostal;          // 6 dígitos
    public ZonaDoc zona;                 // { tipo: "CAT"|"FHM", nivel: "ZONA_1"|"ZONA_2"|"ZONA_3" }
    public String colonia;               // opcional
    public String municipio;             // opcional
    public GiroDoc giro;                 // { nombre, claveIncendio }
    public String estadoUbicacion;       // "COMPLETA" | "INCOMPLETA"
    public Instant fechaCreacion;
    public Instant fechaActualizacion;
}

public class ZonaDoc {
    public String tipo;    // CAT | FHM
    public String nivel;   // ZONA_1 | ZONA_2 | ZONA_3
}

public class GiroDoc {
    public String nombre;
    public String claveIncendio;
}
```

#### Entidades de Dominio (puro, sin Spring/JPA)
```java
// domain/model/Ubicacion.java
public class Ubicacion {
    private final String ubicacionId;
    private final String descripcionUbicacion;
    private final String codigoPostal;
    private final Zona zona;
    private final String colonia;
    private final String municipio;
    private final Giro giro;
    private final EstadoUbicacion estadoUbicacion;
    private final Instant fechaCreacion;
    private final Instant fechaActualizacion;

    public Ubicacion(String ubicacionId, String descripcionUbicacion, String codigoPostal,
                     Zona zona, String colonia, String municipio, Giro giro,
                     EstadoUbicacion estadoUbicacion, Instant fechaCreacion, Instant fechaActualizacion) {
        this.ubicacionId = Objects.requireNonNull(ubicacionId);
        this.descripcionUbicacion = validarDescripcion(descripcionUbicacion);
        this.codigoPostal = validarCodigoPostal(codigoPostal);
        this.zona = zona;
        this.colonia = colonia;
        this.municipio = municipio;
        this.giro = Objects.requireNonNull(giro, "Giro requerido");
        this.estadoUbicacion = Objects.requireNonNull(estadoUbicacion);
        this.fechaCreacion = Objects.requireNonNull(fechaCreacion);
        this.fechaActualizacion = Objects.requireNonNull(fechaActualizacion);
    }

    public boolean esCompleta() {
        return estadoUbicacion == EstadoUbicacion.COMPLETA &&
               descripcionUbicacion != null && !descripcionUbicacion.isEmpty() &&
               codigoPostal != null && zona != null && giro != null;
    }

    private String validarDescripcion(String desc) {
        if (desc == null || desc.isEmpty() || desc.length() > 255)
            throw new IllegalArgumentException("Descripción debe tener 1-255 caracteres");
        return desc;
    }

    private String validarCodigoPostal(String cp) {
        if (cp == null || !cp.matches("\\d{6}"))
            throw new IllegalArgumentException("Código postal debe tener 6 dígitos");
        return cp;
    }
}

public enum EstadoUbicacion {
    COMPLETA, INCOMPLETA
}

public record Zona(String tipo, String nivel) {}
public record Giro(String nombre, String claveIncendio) {}
```

#### Mapper — `UbicacionMapper`
```java
// infrastructure/adapter/out/persistence/mapper/UbicacionMapper.java
public class UbicacionMapper {
    public Ubicacion toDomain(UbicacionDoc doc) {
        if (doc == null) return null;
        return new Ubicacion(
            doc.ubicacionId,
            doc.descripcionUbicacion,
            doc.codigoPostal,
            new Zona(doc.zona.tipo, doc.zona.nivel),
            doc.colonia,
            doc.municipio,
            new Giro(doc.giro.nombre, doc.giro.claveIncendio),
            EstadoUbicacion.valueOf(doc.estadoUbicacion),
            doc.fechaCreacion,
            doc.fechaActualizacion
        );
    }

    public UbicacionDoc toDocument(Ubicacion ubicacion) {
        UbicacionDoc doc = new UbicacionDoc();
        doc.ubicacionId = ubicacion.getUbicacionId();
        doc.descripcionUbicacion = ubicacion.getDescripcionUbicacion();
        doc.codigoPostal = ubicacion.getCodigoPostal();
        doc.zona = new ZonaDoc();
        doc.zona.tipo = ubicacion.getZona().tipo();
        doc.zona.nivel = ubicacion.getZona().nivel();
        doc.colonia = ubicacion.getColonia();
        doc.municipio = ubicacion.getMunicipio();
        doc.giro = new GiroDoc();
        doc.giro.nombre = ubicacion.getGiro().nombre();
        doc.giro.claveIncendio = ubicacion.getGiro().claveIncendio();
        doc.estadoUbicacion = ubicacion.getEstadoUbicacion().name();
        doc.fechaCreacion = ubicacion.getFechaCreacion();
        doc.fechaActualizacion = ubicacion.getFechaActualizacion();
        return doc;
    }
}
```

#### Índices en PostgreSQL
```sql
-- Parte de migración Flyway (V5__create_cotizaciones_table.sql o posterior)
CREATE INDEX idx_cotizaciones_numero_folio ON cotizaciones(numero_folio);
CREATE INDEX idx_cotizaciones_ubicaciones_estado ON cotizaciones USING GIN (ubicaciones jsonb_path_ops);
```

---

### Ports y Adapters (Arquitectura Hexagonal)

#### Output Port (dominio puro)
```java
// domain/port/out/ZipCodeLookupPort.java
public interface ZipCodeLookupPort {
    ZipCodeInfo obtenerDatos(String codigoPostal) throws ZipCodeNotFoundException;
}

public record ZipCodeInfo(String codigoPostal, String zona, String nivel, String colonia, String municipio) {}
public class ZipCodeNotFoundException extends RuntimeException {}
```

#### Input Port (casos de uso)
```java
// domain/port/in/GestionUbicacionesUseCase.java
public interface GestionUbicacionesUseCase {
    Cotizacion agregarUbicacion(String numeroFolio, AgregarUbicacionCommand command) throws CotizacionNotFoundException;
    Cotizacion actualizarUbicacion(String numeroFolio, String ubicacionId, ActualizarUbicacionCommand command) throws CotizacionNotFoundException, OptimisticLockException;
    Cotizacion eliminarUbicacion(String numeroFolio, String ubicacionId, Integer version) throws CotizacionNotFoundException;
    List<Ubicacion> listarUbicaciones(String numeroFolio) throws CotizacionNotFoundException;
}

public record AgregarUbicacionCommand(String descripcionUbicacion, String codigoPostal, String giroClave) {}
public record ActualizarUbicacionCommand(String descripcionUbicacion, String codigoPostal, String giroClave, Integer version) {}
```

#### HTTP Adapter (client saliente a plataforma-core-ohs)
```java
// infrastructure/adapter/out/client/CoreOhsHttpAdapter.java
@Component
public class CoreOhsHttpAdapter implements ZipCodeLookupPort {
    private final RestTemplate restTemplate;
    private static final String CORE_OHS_URL = "${plataforma-core-ohs.base-url}";

    @Override
    public ZipCodeInfo obtenerDatos(String codigoPostal) {
        try {
            String url = CORE_OHS_URL + "/v1/zip-codes/" + codigoPostal;
            ResponseEntity<ZipCodeResponse> response = restTemplate.getForEntity(url, ZipCodeResponse.class);
            ZipCodeResponse resp = response.getBody();
            return new ZipCodeInfo(resp.codigoPostal, resp.zona.tipo, resp.zona.nivel, resp.colonia, resp.municipio);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ZipCodeNotFoundException("CP " + codigoPostal + " no existe");
        } catch (Exception e) {
            throw new RuntimeException("Error al consultar plataforma-core-ohs", e);
        }
    }
}

public record ZipCodeResponse(String codigoPostal, ZonaResponse zona, String colonia, String municipio) {}
public record ZonaResponse(String tipo, String nivel) {}
```

### API Endpoints

#### plataforma-core-ohs

##### GET /v1/zip-codes/{zipCode}
- **Descripción**: Obtiene información de zona técnica y localización para un código postal colombiano.
- **Auth requerida**: sí (solo llamadas internas desde plataforma-danos-back; token de servicio).
- **Path Parameters**: `zipCode` (string, exactamente 6 dígitos).
- **Response 200**:
  ```json
  {
    "codigo_postal": "110111",
    "zona": {
      "tipo": "CAT",
      "nivel": "ZONA_2"
    },
    "colonia": "La Candelaria",
    "municipio": "Bogotá D.C.",
    "estado": "Cundinamarca"
  }
  ```
- **Response 400**: formato de código postal inválido.
- **Response 404**: código postal no encontrado en el catálogo.
- **Response 503**: servicio de catálogos no disponible.

---

#### plataforma-danos-back (Spring Boot REST Controller)

##### POST /api/v1/cotizaciones/{numero_folio}/ubicaciones
```java
@PostMapping("/{numeroFolio}/ubicaciones")
@PreAuthorize("hasRole('EJECUTIVO_CUENTA')")
public ResponseEntity<CotizacionResponse> agregarUbicacion(
    @PathVariable String numeroFolio,
    @RequestBody @Valid AgregarUbicacionRequest request,
    @AuthenticationPrincipal JwtTokenProvider token
) {
    // Service orquesta: validar CP → resolver zona → crear ubicación → persistir → retornar
    Cotizacion cotizacion = gestionUbicacionesService.agregarUbicacion(
        numeroFolio,
        new AgregarUbicacionCommand(request.descripcionUbicacion(), request.codigoPostal(), request.claveIncendio())
    );
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(cotizacionMapper.toResponse(cotizacion));
}
```

**Request:**
```json
{
  "descripcion_ubicacion": "Local principal en Avenida Paseo",
  "codigo_postal": "110111",
  "clave_incendio": "REST01"
}
```

**Response 201:**
```json
{
  "numeroFolio": "COT-000123",
  "estadoCotizacion": "EN_PROCESO",
  "version": 2,
  "ubicaciones": [
    {
      "ubicacionId": "550e8400-e29b-41d4-a716-446655440000",
      "descripcionUbicacion": "Local principal centro",
      "codigoPostal": "110111",
      "zona": { "tipo": "CAT", "nivel": "ZONA_2" },
      "colonia": "La Candelaria",
      "municipio": "Bogotá D.C.",
      "giro": { "nombre": "Restaurante", "claveIncendio": "REST01" },
      "estadoUbicacion": "COMPLETA",
      "fechaCreacion": "2026-04-19T14:30:00Z",
      "fechaActualizacion": "2026-04-19T14:30:00Z"
    }
  ],
  "updatedAt": "2026-04-19T14:30:00Z"
}
```

**Responses:**
- 201: Ubicación creada exitosamente, agregado versión+1
- 400: Descripción vacía/inválida, CP inválido (no 6 dígitos)
- 401: Token ausente, inválido o expirado
- 404: Cotización no encontrada
- 503: plataforma-core-ohs no disponible (timeout, error 5xx)

##### GET /api/v1/cotizaciones/{numero_folio}/ubicaciones
```java
@GetMapping("/{numeroFolio}/ubicaciones")
@PreAuthorize("hasRole('EJECUTIVO_CUENTA')")
public ResponseEntity<CotizacionResponse> listarUbicaciones(
    @PathVariable String numeroFolio,
    @AuthenticationPrincipal JwtTokenProvider token
) {
    Cotizacion cotizacion = repositoryPort.obtenerPorFolio(numeroFolio)
        .orElseThrow(() -> new CotizacionNotFoundException(numeroFolio));
    return ResponseEntity.ok(cotizacionMapper.toResponse(cotizacion));
}
```

**Response 200:** (igual a POST, solo con ubicaciones[])
- 401, 404: igual que POST

##### PATCH /api/v1/cotizaciones/{numero_folio}/ubicaciones/{ubicacion_id}
```java
@PatchMapping("/{numeroFolio}/ubicaciones/{ubicacionId}")
@PreAuthorize("hasRole('EJECUTIVO_CUENTA')")
public ResponseEntity<CotizacionResponse> actualizarUbicacion(
    @PathVariable String numeroFolio,
    @PathVariable String ubicacionId,
    @RequestBody @Valid ActualizarUbicacionRequest request,
    @AuthenticationPrincipal JwtTokenProvider token
) {
    // Service valida version (optimistic locking), reconsulta CP si cambió, persiste, incrementa version
    Cotizacion cotizacion = gestionUbicacionesService.actualizarUbicacion(
        numeroFolio,
        ubicacionId,
        new ActualizarUbicacionCommand(request.descripcionUbicacion(), request.codigoPostal(), request.claveIncendio(), request.version())
    );
    return ResponseEntity.ok(cotizacionMapper.toResponse(cotizacion));
}
```

**Request:**
```json
{
  "descripcionUbicacion": "Local A actualizado",
  "codigoPostal": "760001",
  "claveIncendio": "REST01",
  "version": 2
}
```

**Response 200:** (igual a POST)
- 400, 401, 404: igual que POST
- 409: Conflict — version no coincide. Body: `{ "status": 409, "detail": "La ubicación fue modificada por otro usuario. Recargue e intente de nuevo." }`

##### DELETE /api/v1/cotizaciones/{numero_folio}/ubicaciones/{ubicacion_id}
```java
@DeleteMapping("/{numeroFolio}/ubicaciones/{ubicacionId}")
@PreAuthorize("hasRole('EJECUTIVO_CUENTA')")
public ResponseEntity<Void> eliminarUbicacion(
    @PathVariable String numeroFolio,
    @PathVariable String ubicacionId,
    @RequestParam(required = false) Integer version,
    @AuthenticationPrincipal JwtTokenProvider token
) {
    // Service: valida que no sea última ubicación si estado != BORRADOR, elimina, incrementa version
    gestionUbicacionesService.eliminarUbicacion(numeroFolio, ubicacionId, version);
    return ResponseEntity.noContent().build();
}
```

**Responses:**
- 204: Eliminada exitosamente (sin body)
- 401, 404: igual que POST
- 409: Conflict (versión no coincide o cambios concurrentes)
- 422: Unprocessable — última ubicación no eliminable en estado EN_PROCESO/CALCULADA

---

### Diseño Frontend (Angular 19 + Signals)

#### Componentes nuevos (Standalone)
| Componente | Archivo | Inputs | Outputs | Descripción |
|------------|---------|--------|---------|-------------|
| `UbicacionesPageComponent` | `src/app/ui/quotes/pages/ubicaciones.page.ts` | `folio: Signal<string>` | navegación | Página principal `/quotes/{folio}/locations` |
| `UbicacionesGridComponent` | `src/app/ui/quotes/components/ubicaciones-grid.component.ts` | `ubicaciones: Signal<Ubicacion[]>`, `loading: Signal<boolean>` | `edit, delete` | Tabla/grilla de ubicaciones con acciones |
| `UbicacionChipComponent` | `src/app/ui/quotes/components/ubicacion-chip.component.ts` | `ubicacion: Ubicacion` | — | Chip/badge dumb para mostrar ubicación (design system `.loc-chip`) |
| `UbicacionEditorModalComponent` | `src/app/ui/quotes/components/ubicacion-editor.component.ts` | `isOpen: Signal<boolean>`, `ubicacion: Signal<Ubicacion \| null>` | `saved, cancelled` | Modal de creación/edición con validación |
| `UbicacionAlertasComponent` | `src/app/ui/quotes/components/ubicacion-alertas.component.ts` | `ubicaciones: Signal<Ubicacion[]>` | — | Muestra alertas de ubicaciones incompletas (no bloquea) |

#### Página principal
```typescript
// src/app/ui/quotes/pages/ubicaciones.page.ts
@Component({
  selector: 'app-ubicaciones-page',
  standalone: true,
  imports: [
    CommonModule,
    UbicacionesGridComponent,
    UbicacionEditorModalComponent,
    UbicacionAlertasComponent
  ],
  template: `
    <div class="ubicaciones-page">
      <h1>Ubicaciones Asegurables</h1>
      <app-ubicacion-alertas [ubicaciones]="ubicaciones()" />
      <button (click)="abrirEditor()" class="btn btn-primary">Agregar Ubicación</button>
      <app-ubicaciones-grid 
        [ubicaciones]="ubicaciones()" 
        [loading]="loading()"
        (edit)="editarUbicacion($event)"
        (delete)="eliminarUbicacion($event)" />
      <app-ubicacion-editor 
        [isOpen]="isEditorOpen()" 
        [ubicacion]="ubicacionEnEdicion()"
        (saved)="onGuardado($event)"
        (cancelled)="isEditorOpen.set(false)" />
      <div class="actions">
        <button [disabled]="!tieneUbicacionCompleta()" (click)="irCalcular()">
          Calcular
        </button>
      </div>
    </div>
  `
})
export class UbicacionesPageComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private ubicacionesUseCase = inject(CrearUbicacionUseCase);

  folio = signal<string>('');
  ubicaciones = signal<Ubicacion[]>([]);
  loading = signal(false);
  isEditorOpen = signal(false);
  ubicacionEnEdicion = signal<Ubicacion | null>(null);

  tieneUbicacionCompleta = computed(() =>
    this.ubicaciones().some(u => u.estadoUbicacion === 'COMPLETA')
  );

  ngOnInit() {
    this.folio.set(this.route.snapshot.paramMap.get('folio') || '');
    this.cargarUbicaciones();
  }

  cargarUbicaciones() {
    this.loading.set(true);
    this.ubicacionesUseCase.listar(this.folio()).subscribe({
      next: (ubicaciones) => this.ubicaciones.set(ubicaciones),
      error: (err) => this.manejarError(err),
      finalize: () => this.loading.set(false)
    });
  }

  abrirEditor() {
    this.ubicacionEnEdicion.set(null);
    this.isEditorOpen.set(true);
  }

  editarUbicacion(ubicacion: Ubicacion) {
    this.ubicacionEnEdicion.set(ubicacion);
    this.isEditorOpen.set(true);
  }

  onGuardado(ubicacion: Ubicacion) {
    this.cargarUbicaciones();
    this.isEditorOpen.set(false);
  }

  eliminarUbicacion(ubicacion: Ubicacion) {
    if (confirm('¿Eliminar esta ubicación?')) {
      this.ubicacionesUseCase.eliminar(this.folio(), ubicacion.ubicacionId).subscribe({
        next: () => this.cargarUbicaciones(),
        error: (err) => this.manejarError(err)
      });
    }
  }

  irCalcular() {
    this.router.navigate(['/quotes', this.folio(), 'calculation']);
  }

  private manejarError(err: HttpErrorResponse) {
    console.error('Error:', err);
    // Mostrar toast/snackbar con mensaje de error
  }
}
```

#### Use Cases (Application Layer)
```typescript
// src/app/application/quotes/crear-ubicacion.usecase.ts
@Injectable({ providedIn: 'root' })
export class CrearUbicacionUseCase {
  private repo = inject(UbicacionHttpRepository);

  agregar(folio: string, command: AgregarUbicacionCommand): Observable<Ubicacion> {
    return this.repo.agregar(folio, command);
  }

  actualizar(folio: string, ubicacionId: string, command: ActualizarUbicacionCommand): Observable<Ubicacion> {
    return this.repo.actualizar(folio, ubicacionId, command);
  }

  eliminar(folio: string, ubicacionId: string): Observable<void> {
    return this.repo.eliminar(folio, ubicacionId);
  }

  listar(folio: string): Observable<Ubicacion[]> {
    return this.repo.listar(folio);
  }
}
```

#### HTTP Repository (Infrastructure)
```typescript
// src/app/infrastructure/quotes/ubicacion-http.repository.ts
@Injectable({ providedIn: 'root' })
export class UbicacionHttpRepository {
  private http = inject(HttpClient);
  private baseUrl = `${environment.apiUrl}/api/v1/cotizaciones`;

  agregar(folio: string, command: AgregarUbicacionCommand): Observable<Ubicacion> {
    return this.http.post<Ubicacion>(`${this.baseUrl}/${folio}/ubicaciones`, command);
  }

  actualizar(folio: string, ubicacionId: string, command: ActualizarUbicacionCommand): Observable<Ubicacion> {
    return this.http.patch<Ubicacion>(
      `${this.baseUrl}/${folio}/ubicaciones/${ubicacionId}`,
      command
    ).pipe(
      catchError((err: HttpErrorResponse) => {
        if (err.status === 409) {
          throw new OptimisticLockError('Conflicto de versión. Recargue e intente de nuevo.');
        }
        throw err;
      })
    );
  }

  eliminar(folio: string, ubicacionId: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${folio}/ubicaciones/${ubicacionId}`);
  }

  listar(folio: string): Observable<Ubicacion[]> {
    return this.http.get<{ ubicaciones: Ubicacion[] }>(
      `${this.baseUrl}/${folio}/ubicaciones`
    ).pipe(map(res => res.ubicaciones || []));
  }
}
```

#### Domain Model
```typescript
// src/app/domain/quotes/model/ubicacion.model.ts
export interface Ubicacion {
  ubicacionId: string;
  descripcionUbicacion: string;
  codigoPostal: string;
  zona: { tipo: 'CAT' | 'FHM'; nivel: 'ZONA_1' | 'ZONA_2' | 'ZONA_3' };
  colonia?: string;
  municipio?: string;
  giro: { nombre: string; claveIncendio: string };
  estadoUbicacion: 'COMPLETA' | 'INCOMPLETA';
  fechaCreacion: string;
  fechaActualizacion: string;
}

export interface AgregarUbicacionCommand {
  descripcionUbicacion: string;
  codigoPostal: string;
  claveIncendio: string;
}

export interface ActualizarUbicacionCommand extends AgregarUbicacionCommand {
  version: number;
}
```

#### Validación de cliente (Directive)
```typescript
// src/app/core/directives/codigo-postal.directive.ts
@Directive({
  selector: '[appCodigoPostal]',
  standalone: true
})
export class CodigoPostalDirective {
  @HostListener('input', ['$event']) onInput(event: KeyboardEvent) {
    const input = event.target as HTMLInputElement;
    input.value = input.value.replace(/\D/g, '').slice(0, 6);
  }
}
```

#### Notas de Implementación Frontend

- Usar **Signals** (`signal()`, `computed()`) para estado reactivo local en componentes página
- Dumb components (`UbicacionChipComponent`) reciben datos via `@Input()` y emiten via `@Output()`
- HTTP Repository mapea errores 409 a `OptimisticLockError` personalizado
- Modal de editor valida descripción (max 255 chars) y código postal (6 dígitos) en cliente
- Botón "Calcular" usa `computed()` para deshabilitar si `!tieneUbicacionCompleta()`
- Usar `takeUntilDestroyed()` en suscripciones para evitar memory leaks
- Design system `.loc-chip` class para los chips de ubicación
- Toast/snackbar al guardar exitosamente o ante errores

---

## 3. LISTA DE TAREAS

> Checklist accionable. Marcar `[x]` al completar. QA monitorea progreso.

### Backend — plataforma-danos-back (Java 21 + Spring Boot 3.4)

#### Implementación — Dominio
- [ ] Crear `domain/model/Ubicacion.java` (record o clase inmutable) con validaciones
- [ ] Crear `domain/model/vo/CodigoPostal.java` value object con regex `^\d{6}$`
- [ ] Crear `domain/model/vo/Zona.java` record con tipo (CAT/FHM) y nivel (ZONA_1/2/3)
- [ ] Crear `domain/model/vo/Giro.java` record con nombre y claveIncendio
- [ ] Crear `domain/model/Cotizacion.java` extendida con método `agregarUbicacion()`, `actualizarUbicacion()`, `eliminarUbicacion()`
- [ ] Crear `domain/port/out/ZipCodeLookupPort.java` interface para consultar plataforma-core-ohs
- [ ] Crear `domain/port/in/GestionUbicacionesUseCase.java` interface con comandos de entrada

#### Implementación — Service
- [ ] Crear `domain/service/GestionUbicacionesService.java` (implementa use case)
  - Validar CodigoPostal antes de consultar core-ohs
  - Consumir `ZipCodeLookupPort` para enriquecer zona
  - Manejo de excepciones: `ZipCodeNotFoundException` → 400, timeout → 503
  - Validar último ubicación en PATCH/DELETE
  - Incrementar version en cada mutación
- [ ] Crear `domain/service/UbicacionFactory.java` para crear `Ubicacion` con estado `COMPLETA|INCOMPLETA`

#### Implementación — Persistencia
- [ ] Extender `CotizacionEntity.java`: agregar `@JdbcTypeCode(SqlTypes.JSON) List<UbicacionDoc> ubicaciones`
- [ ] Crear `UbicacionDoc.java` (POJO plano para JSONB serialization)
- [ ] Crear `infrastructure/adapter/out/persistence/mapper/UbicacionMapper.java` (domain ↔ doc)
- [ ] Crear `infrastructure/adapter/out/persistence/CotizacionJpaRepository.java` método personalizado si es necesario
- [ ] Crear `infrastructure/adapter/out/persistence/CotizacionJpaAdapter.java` método `guardarUbicaciones()`
- [ ] Flyway migration `V##__add_ubicaciones_jsonb.sql`:
  ```sql
  ALTER TABLE cotizaciones ADD COLUMN ubicaciones jsonb DEFAULT '[]';
  CREATE INDEX idx_cotizaciones_ubicaciones_estado ON cotizaciones USING GIN (ubicaciones);
  ```

#### Implementación — HTTP Client
- [ ] Crear `infrastructure/adapter/out/client/CoreOhsHttpAdapter.java` (implementa `ZipCodeLookupPort`)
  - Usar `RestTemplate` con timeout 5s
  - Mapear respuesta `{ codigo_postal, zona, colonia, municipio }`
  - Capturar `HttpClientErrorException.NotFound` → `ZipCodeNotFoundException`
  - Capturar timeout/5xx → `RuntimeException` (propagado a 503)
- [ ] Registrar en `application.properties`:
  ```properties
  plataforma-core-ohs.base-url=http://localhost:9091
  plataforma-core-ohs.timeout=5000
  ```

#### Implementación — Controller & DTOs
- [ ] Crear `infrastructure/adapter/in/web/dto/AgregarUbicacionRequest.java` record
- [ ] Crear `infrastructure/adapter/in/web/dto/ActualizarUbicacionRequest.java` record con `version`
- [ ] Crear `infrastructure/adapter/in/web/dto/UbicacionResponse.java` record
- [ ] Crear `infrastructure/adapter/in/web/CotizacionController.java`:
  - `POST /{numeroFolio}/ubicaciones` → 201 CREATED
  - `GET /{numeroFolio}/ubicaciones` → 200 OK
  - `PATCH /{numeroFolio}/ubicaciones/{ubicacionId}` → 200 OK (capturar `OptimisticLockingFailureException` → 409)
  - `DELETE /{numeroFolio}/ubicaciones/{ubicacionId}` → 204 NO_CONTENT
  - `@PreAuthorize("hasRole('EJECUTIVO_CUENTA')")` en cada endpoint
- [ ] Actualizar `GlobalExceptionHandler.java` para manejar:
  - `OptimisticLockingFailureException` → 409 RFC 7807
  - `ZipCodeNotFoundException` → 400 RFC 7807
  - `CodigoPostal` validation → 400 RFC 7807

#### Tests Backend — JUnit 5 + Mockito

**Domain Service Tests**
- [ ] `GestionUbicacionesServiceTest.java`:
  - `test_agregarUbicacion_exitoso_retornaCotizacionConVersion2()` — happy path
  - `test_agregarUbicacion_cpInvalido_lanzaIllegalArgumentException()` — CodigoPostal validation
  - `test_agregarUbicacion_zipCodeNotFound_lanzaZipCodeNotFoundException()` — 404 de core-ohs
  - `test_agregarUbicacion_timeoutCoreOhs_lanzaRuntimeException()` — timeout
  - `test_actualizarUbicacion_versionMismatch_lanzaOptimisticLockException()` — 409 simulation
  - `test_eliminarUbicacion_ultimaEnProceso_lanzaIllegalStateException()` — negocio
  - `test_ubicacionCompleta_conTodosLosCampos_retornaTrue()` — estado
  - Usar `@ExtendWith(MockitoExtension.class)` sin Spring context

**JPA Adapter Tests (@DataJpaTest)**
- [ ] `CotizacionJpaAdapterTest.java`:
  - `test_guardarUbicaciones_persisteJSONBCorrectamente()` — serialización JSONB
  - `test_findByFolio_retornaUbicacionesEnriquecidas()` — deserialización JSONB
  - `test_versionIncrementa_alActualizar()` — `@Version` de JPA

**Controller Tests (@WebMvcTest)**
- [ ] `CotizacionControllerTest.java`:
  - `test_postUbicaciones_sinAutenticacion_retorna401()` — @PreAuthorize
  - `test_postUbicaciones_cpInvalido_retorna400()` — validation + RFC 7807
  - `test_postUbicaciones_exitoso_retorna201()` — happy path
  - `test_patchUbicaciones_versionMismatch_retorna409()` — OptimisticLocking capturado
  - `test_deleteUbicaciones_exitoso_retorna204()` — 204 sin body
  - `test_deleteUbicaciones_ultimaEnProceso_retorna422()` — negocio bloqueado
  - Usar `MockMvc` con `testRestTemplate` mock

### Frontend — cotizador-danos-web (Angular 19)

#### Implementación — Models & Ports
- [ ] Crear `src/app/domain/quotes/model/ubicacion.model.ts`:
  ```typescript
  export interface Ubicacion { ubicacionId, descripcionUbicacion, codigoPostal, zona, giro, estadoUbicacion, ... }
  export interface AgregarUbicacionCommand { ... }
  export interface ActualizarUbicacionCommand extends AgregarUbicacionCommand { version: number }
  ```
- [ ] Crear `src/app/domain/quotes/port/ubicacion.repository.port.ts` (interface vacía, solo tipo)

#### Implementación — Use Cases
- [ ] Crear `src/app/application/quotes/crear-ubicacion.usecase.ts` @Injectable
  - `agregar(folio, command): Observable<Ubicacion>`
  - `actualizar(folio, ubicacionId, command): Observable<Ubicacion>`
  - `eliminar(folio, ubicacionId): Observable<void>`
  - `listar(folio): Observable<Ubicacion[]>`

#### Implementación — HTTP Repository
- [ ] Crear `src/app/infrastructure/quotes/ubicacion-http.repository.ts` @Injectable
  - POST, PATCH, DELETE, GET con mapeo de errores
  - Capturar 409 → lanzar `OptimisticLockError` personalizado
  - Usar `httpClient.post/patch/delete/get`

#### Implementación — Componentes
- [ ] `src/app/ui/quotes/pages/ubicaciones.page.ts`:
  - Standalone component con `signal`, `computed`
  - Carga ubicaciones en `ngOnInit()` via use case
  - Emit `tieneUbicacionCompleta = computed(() => ubicaciones().some(...))`
  - Botón "Calcular" `[disabled]="!tieneUbicacionCompleta()"`

- [ ] `src/app/ui/quotes/components/ubicaciones-grid.component.ts`:
  - Input: `ubicaciones: Signal<Ubicacion[]>`
  - Outputs: `edit, delete` EventEmitter
  - Renderiza tabla con acciones

- [ ] `src/app/ui/quotes/components/ubicacion-chip.component.ts`:
  - Input: `ubicacion: Ubicacion`
  - Template: `<span class="loc-chip [incompleta]">{{ ubicacion.descripcionUbicacion }}</span>`
  - Dumb component (solo display)

- [ ] `src/app/ui/quotes/components/ubicacion-editor.component.ts`:
  - Input: `isOpen: Signal<boolean>`, `ubicacion: Signal<Ubicacion | null>`
  - Outputs: `saved, cancelled`
  - Form: descripción (max 255), codigoPostal (6 dígitos), claveIncendio
  - Modal con validación en cliente + loading
  - Capturar error 409 y mostrar confirmación de recarga

- [ ] `src/app/ui/quotes/components/ubicacion-alertas.component.ts`:
  - Input: `ubicaciones: Signal<Ubicacion[]>`
  - Renderiza alerta si hay incompletas
  - Color warning (naranja), no bloquea

#### Implementación — Directivas & Pipes
- [ ] `src/app/core/directives/codigo-postal.directive.ts`:
  - @HostListener input: filtra no-dígitos, max 6
- [ ] `src/app/core/pipes/estado-ubicacion.pipe.ts`: `COMPLETA → 'Completa', INCOMPLETA → 'Incompleta'`

#### Implementación — Rutas
- [ ] `src/app/app-routing.module.ts` o `app.config.ts`:
  - Route `/quotes/:folio/locations` → `UbicacionesPageComponent`
  - Guard: `CanActivateFn` para autenticación (reutilizar existente)

#### Tests Frontend — Jest + TestBed

**Componentes**
- [ ] `ubicaciones.page.spec.ts`:
  - `should load ubicaciones on init`
  - `should disable calcular button when no ubicacion completa`
  - `should navigate to /calculation on irCalcular`
  - `should handle 409 error gracefully`

- [ ] `ubicaciones-grid.component.spec.ts`:
  - `should render list of ubicaciones`
  - `should emit edit when row clicked`
  - `should emit delete when action clicked`
  - `should show empty state when no ubicaciones`

- [ ] `ubicacion-editor.component.spec.ts`:
  - `should validate codigo postal format (6 digits)`
  - `should validate descripcion max 255 chars`
  - `should emit saved on success`
  - `should show error message on 400/404`
  - `should show conflict modal on 409`

- [ ] `ubicacion-alertas.component.spec.ts`:
  - `should display alert if incompletas exist`
  - `should not display if all completas`

**Use Cases**
- [ ] `crear-ubicacion.usecase.spec.ts`:
  - `agregar should call repository.agregar`
  - `actualizar should call repository.actualizar`
  - `eliminar should call repository.eliminar`
  - `listar should call repository.listar`

**Directivas**
- [ ] `codigo-postal.directive.spec.ts`:
  - `should filter non-digits`
  - `should limit to 6 characters`

### QA — Test Plan

#### Criterios Gherkin
- [ ] `/gherkin-case-generator` para HU-01 a HU-06 (6 historias × 3 criterios promedio)

#### Riesgo ASD (Seguridad, Disponibilidad, Integridad)
- [ ] `/risk-identifier` → matriz ASD:
  - **Seguridad**: autenticación JWT, @PreAuthorize en endpoints
  - **Disponibilidad**: timeout core-ohs 5s, graceful degradation
  - **Integridad**: optimistic locking (version), CP validation en 2 capas

#### Test Coverage
- [ ] Backend: >= 80% en `domain/service/`, `adapter/out/`
- [ ] Frontend: >= 80% en use cases, componentes principales
- [ ] **Cobertura de criterios**: cada CRITERIO-X tiene test case

#### Validaciones Funcionales
- [ ] Agregar ubicación con CP válido → se resuelve zona automáticamente
- [ ] Agregar ubicación con CP inválido → error 400 con detail claro
- [ ] Editar ubicación con cambio de versión → error 409 (simular con 2 navegadores)
- [ ] Eliminar última ubicación en EN_PROCESO → error 422, botón deshabilitado en UI
- [ ] Ubicación incompleta (sin CP) → alerta visible, no bloquea otras acciones
- [ ] Botón "Calcular" deshabilitado sin ubicacion completa → habilitado cuando existe ≥1
- [ ] Timeout de core-ohs (>5s) → no persiste ubicación, muestra error 503
- [ ] Versión del agregado se incrementa en POST/PATCH/DELETE

#### Integración
- [ ] Flujo completo: crear folio (SPEC-002) → datos generales (SPEC-003) → **ubicaciones (SPEC-004)** → coberturas (SPEC-005) → cálculo (SPEC-006)
- [ ] Persistencia: recarga `/quotes/{folio}/locations` muestra ubicaciones guardadas
- [ ] Auth: solo EJECUTIVO_CUENTA accede a endpoints; sin token → 401
- [ ] Error handling: RFC 7807 en todos los endpoints de error

#### Performance
- [ ] POST/PATCH ubicación: < 2s (incluyendo consulta core-ohs)
- [ ] GET ubicaciones: < 500ms
- [ ] Frontend: no memory leaks (signals cleanup, takeUntilDestroyed en suscripciones)

#### Estado Final
- [ ] Actualizar frontmatter: `status: IMPLEMENTED` cuando todo esté completo y testeado

---

## Dependencias entre Historias de Usuario

```
HU-01 (Agregar ubicación)
  ├─→ HU-02 (Validar CP y obtener nivel_zona)
  ├─→ HU-03 (Editar ubicación)
  ├─→ HU-04 (Eliminar ubicación)
  └─→ HU-05 (Alertas de incompleta)

Dependencia externa: SPEC-002 (Folio de cotización debe existir)
```

---

## Notas Técnicas

1. **Optimistic Locking**: El campo `version` previene sobrescrituras concurrentes. Cada mutación (POST/PUT/DELETE) incrementa la versión del agregado raíz `cotizacion`.

2. **Validación en Cascada**:
   - Cliente: máscara de CP (6 dígitos), max 255 chars descripción
   - Backend: formato de CP + consulta a core-ohs
   - Persistencia: transacción atómica del agregado

3. **Errores de Integración**:
   - core-ohs 404 → backend 400 (usuario ve "CP inválido")
   - core-ohs 503 → backend 503 (usuario ve "Servicio temporalmente no disponible")

4. **Estado de Ubicación**:
   - `COMPLETA`: descripción + CP válido + nivel_zona resuelto
   - `INCOMPLETA`: faltan uno o más campos obligatorios
   - La transición es automática cuando se completan campos.

5. **Restricciones por Estado de Cotización**:
   - `BORRADOR`: todas las operaciones permitidas (agregar, editar, eliminar) sin límite
   - `EN_PROCESO` | `CALCULADA`: no se puede eliminar última ubicación
   - Mínimo 1 ubicación completa para transicionar a EN_PROCESO (validación en SPEC-003)

