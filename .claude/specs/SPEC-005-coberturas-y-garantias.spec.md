---
id: SPEC-005
status: IMPLEMENTED
feature: coberturas-y-garantias
created: 2026-04-19
updated: 2026-04-20
author: spec-generator
version: "2.0"
related-specs: [SPEC-002, SPEC-004, SPEC-006]
---

# Spec: Selección de Coberturas y Garantías por Ubicación

> **Estado:** `DRAFT` → aprobar con `status: APPROVED` antes de iniciar implementación.
> **Ciclo de vida:** DRAFT → APPROVED → IN_PROGRESS → IMPLEMENTED → DEPRECATED

---

## 1. REQUERIMIENTOS

### Descripción

Esta épica cubre la cuarta pantalla del flujo `/quotes/{folio}/technical-info`. El Ejecutivo de Cuenta selecciona las coberturas aplicables (ej. Incendio, Equipo Electrónico, Responsabilidad Civil) y sus garantías técnicas asociadas para cada ubicación del cotizador. El sistema consulta la tasa base de Incendio desde `plataforma-core-ohs` usando la clave de incendio del giro del asegurado, y permite configurar suma asegurada y deducibles por cobertura y ubicación. Los cambios se persisten con validación de versión (optimistic locking) para evitar sobrescrituras concurrentes.

### Requerimiento de Negocio

El Ejecutivo de Cuenta necesita una interfaz flexible para especificar exactamente qué riesgos asegura en cada ubicación del inmueble o negocio. Las coberturas son opcionales (excepto Incendio, que es obligatoria si existe al menos una ubicación), pero cada una requiere suma asegurada y deducible válidos. Las garantías técnicas son sub-especificaciones opcionales de una cobertura (ej. portátiles bajo cobertura de Equipo Electrónico). El sistema debe recuperar dinámicamente la tasa base de Incendio desde el catálogo actuarial usando el código de giro del asegurado, permitiendo entrada manual con advertencia si la consulta falla.

### Historias de Usuario

#### HU-01: Seleccionar coberturas aplicables para una ubicación

```
Como:        Ejecutivo de Cuenta en el flujo de cotización
Quiero:      seleccionar qué coberturas aplican para una ubicación específica
Para:        determinar exactamente qué riesgos serán asegurados en esa ubicación

Prioridad:   Alta
Estimación:  M
Dependencias: SPEC-002 (folio creado)
Capa:        Ambas
```

#### Criterios de Aceptación — HU-01

**Happy Path**
```gherkin
CRITERIO-1.1: Cargar catálogo de coberturas disponibles
  Dado que:  el Ejecutivo de Cuenta navega a /quotes/{folio}/technical-info
  Cuando:    se renderiza la pantalla de la primera ubicación
  Entonces:  el sistema carga el catálogo de coberturas desde plataforma-core-ohs
  Y:         muestra un checkboxlist con todas las coberturas disponibles (Incendio, Equipo Electrónico, Responsabilidad Civil, etc.)
  Y:         la cobertura de Incendio está pre-seleccionada
  Y:         el usuario puede seleccionar/deseleccionar otras coberturas
```

**Error Path**
```gherkin
CRITERIO-1.2: Fallo al cargar catálogo de coberturas
  Dado que:  plataforma-core-ohs no responde al consultar GET /v1/coverages
  Cuando:    se intenta cargar la pantalla technical-info
  Entonces:  plataforma-danos-back responde con HTTP 503
  Y:         la SPA muestra un mensaje de error con opción de reintentar
  Y:         la pantalla no queda bloqueada; el usuario puede navegar atrás
```

**Edge Case**
```gherkin
CRITERIO-1.3: Deseleccionar cobertura obligatoria de Incendio
  Dado que:  el usuario intenta deseleccionar la cobertura de Incendio
  Cuando:    hace clic en el checkbox de Incendio para desmarcarlo
  Entonces:  la UI impide la deselección con un tooltip que dice "Incendio es obligatoria"
  Y:         el checkbox permanece marcado
```

---

#### HU-02: Consultar tasa base de Incendio por clave de giro

```
Como:        Sistema (interno)
Quiero:      obtener la tasa base de Incendio desde plataforma-core-ohs
Para:        alimentar los cálculos actuariales y mostrar información de tarificación al usuario

Prioridad:   Alta
Estimación:  S
Dependencias: HU-01, SPEC-004 (clave de incendio disponible en el agregado)
Capa:        Backend
```

#### Criterios de Aceptación — HU-02

**Happy Path**
```gherkin
CRITERIO-2.1: Consultar tasa base exitosamente desde catálogo
  Dado que:  la ubicación tiene giro.clave_incendio = "REST01" (ej. giro "Restaurante")
  Cuando:    plataforma-danos-back procesa la solicitud de guardar coberturas con Incendio seleccionada
  Entonces:  consulta GET /v1/tariffs/fire?clave_incendio=REST01 a plataforma-core-ohs
  Y:         recibe la tasa_base_incendio (ej. 2.5%)
  Y:         almacena el valor en el documento cotizacion.coberturas_por_ubicacion[ubicacion_id].cobertura_incendio.tasa_base
  Y:         retorna HTTP 200 con los datos completos
```

**Error Path**
```gherkin
CRITERIO-2.2: Clave de incendio no existe en catálogo
  Dado que:  la ubicación tiene giro.clave_incendio = "GIRO99" que no existe en plataforma-core-ohs
  Cuando:    plataforma-danos-back consulta GET /v1/tariffs/fire?clave_incendio=GIRO99
  Entonces:  plataforma-core-ohs responde HTTP 404
  Y:         plataforma-danos-back retorna HTTP 422 con detail "Clave de incendio no válida para este giro"
  Y:         no persiste la cobertura de Incendio sin tasa_base válida
```

**Edge Case**
```gherkin
CRITERIO-2.3: Fallo de conectividad con plataforma-core-ohs, permitir entrada manual
  Dado que:  plataforma-core-ohs no responde o timeout (> 5s)
  Cuando:    plataforma-danos-back no puede obtener la tasa base
  Entonces:  retorna HTTP 200 con tasa_base_incendio = null
  Y:         la SPA muestra un input manual para que el usuario ingrese la tasa manualmente
  Y:         valida que sea número decimal entre 0 y 100
  Y:         muestra advertencia amarilla: "Consulta de tarifa automática no disponible; ingrese tasa manualmente"
```

---

#### HU-03: Configurar suma asegurada y deducible por cobertura y ubicación

```
Como:        Ejecutivo de Cuenta en el flujo de cotización
Quiero:      especificar suma asegurada y deducible para cada cobertura seleccionada en una ubicación
Para:        determinar el valor asegurado y la responsabilidad del asegurado en caso de siniestro

Prioridad:   Alta
Estimación:  M
Dependencias: HU-01
Capa:        Ambas
```

#### Criterios de Aceptación — HU-03

**Happy Path**
```gherkin
CRITERIO-3.1: Ingresar suma asegurada y deducible válidos
  Dado que:  el usuario selecciona la cobertura de Equipo Electrónico
  Cuando:    ingresa suma_asegurada = 500000 (COP) y deducible = 5% (o 25000 COP)
  Entonces:  la validación acepta ambos valores
  Y:         habilita el siguiente campo (garantías)
  Y:         muestra confirmación: "Suma asegurada: $500,000 | Deducible: 5%"
```

**Error Path**
```gherkin
CRITERIO-3.2: Suma asegurada inválida
  Dado que:  el usuario intenta ingresar suma_asegurada = 0 o negativa
  Cuando:    intenta guardar la cobertura
  Entonces:  la validación rechaza con error: "Suma asegurada debe ser mayor a $0"
  Y:         el campo se resalta en rojo
  Y:         no permite avanzar sin corregir
```

**Edge Case**
```gherkin
CRITERIO-3.3: Deducible expresado como porcentaje mayor a 100%
  Dado que:  el usuario ingresa deducible = 150%
  Cuando:    intenta guardar
  Entonces:  la validación rechaza con error: "Deducible porcentual no puede exceder 100%"
  Y:         sugiere usar monto absoluto si el deducible es muy alto
```

---

#### HU-04: Asociar garantías técnicas a una cobertura

```
Como:        Ejecutivo de Cuenta en el flujo de cotización
Quiero:      seleccionar garantías técnicas opcionales para una cobertura (ej. portátiles bajo Equipo Electrónico)
Para:        refinar la especificación del riesgo asegurado según necesidades específicas

Prioridad:   Media
Estimación:  M
Dependencias: HU-01, HU-03
Capa:        Ambas
```

#### Criterios de Aceptación — HU-04

**Happy Path**
```gherkin
CRITERIO-4.1: Seleccionar garantías de una cobertura
  Dado que:  el usuario selecciona la cobertura de Equipo Electrónico
  Cuando:    accede a la sección de garantías de esa cobertura
  Entonces:  muestra un checkboxlist con garantías disponibles para Equipo Electrónico:
    - Portátiles
    - Tablets
    - Cámaras
    - Otros periféricos
  Y:         permite seleccionar múltiples garantías o ninguna
  Y:         persiste las garantías seleccionadas asociadas a la cobertura y ubicación
```

**Error Path**
```gherkin
CRITERIO-4.2: Cargar garantías sin definición en catálogo
  Dado que:  una cobertura no tiene garantías disponibles en plataforma-core-ohs
  Cuando:    el usuario navega a garantías de esa cobertura
  Entonces:  muestra mensaje informativo: "No hay garantías disponibles para esta cobertura"
  Y:         el usuario puede seguir adelante sin seleccionar garantías
```

**Edge Case**
```gherkin
CRITERIO-4.3: Cambiar garantías después de guardar
  Dado que:  el usuario ya guardó la cobertura con garantía "Portátiles" seleccionada
  Cuando:    abre nuevamente la sección de garantías y deselecciona "Portátiles"
  Entonces:  actualiza el documento y la versión se incrementa
  Y:         muestra confirmación: "Garantías actualizadas exitosamente"
```

---

#### HU-05: Guardar la selección de coberturas y garantías por ubicación

```
Como:        Ejecutivo de Cuenta en el flujo de cotización
Quiero:      guardar la configuración completa de coberturas y garantías de una ubicación
Para:        persistir los datos y poder continuarlos más tarde o avanzar al cálculo

Prioridad:   Alta
Estimación:  M
Dependencias: HU-01, HU-03, HU-04
Capa:        Ambas
```

#### Criterios de Aceptación — HU-05

**Happy Path**
```gherkin
CRITERIO-5.1: Guardar coberturas y garantías exitosamente
  Dado que:  el usuario completó la selección de coberturas y garantías para una ubicación
  Cuando:    hace clic en el botón "Guardar Configuración"
  Entonces:  plataforma-danos-back persiste PATCH /api/v1/cotizaciones/{numero_folio}/ubicaciones/{ubicacion_id}/coberturas
  Y:         incluye version en el body para optimistic locking
  Y:         retorna HTTP 200 con el agregado actualizado
  Y:         la SPA muestra toast de éxito: "Coberturas guardadas"
  Y:         la version local se actualiza para reflejar el incremento del servidor
```

**Error Path**
```gherkin
CRITERIO-5.2: Conflicto de versión (optimistic locking)
  Dado que:  otro usuario/proceso modificó el mismo agregado cotizacion
  Cuando:    el cliente intenta PATCH con version = 3, pero la versión en BD es 4
  Entonces:  plataforma-danos-back responde HTTP 409
  Y:         detail dice: "La cotización fue modificada por otro usuario. Por favor, recargue."
  Y:         la SPA muestra modal de conflicto con opciones:
    - Recargar y obtener la versión actual
    - Descartar cambios
```

**Edge Case**
```gherkin
CRITERIO-5.3: Guardar sin al menos Incendio en alguna ubicación
  Dado que:  la cotización tiene 2 ubicaciones, y el usuario intenta guardar sin Incendio en una de ellas
  Cuando:    intenta avanzar al siguiente paso (cálculo)
  Entonces:  la validación rechaza: "Cada ubicación debe tener al menos la cobertura de Incendio"
  Y:         resalta la ubicación problemática en la lista
  Y:         requiere que el usuario regrese y agregue Incendio
```

---

### Reglas de Negocio

1. **Cobertura de Incendio obligatoria**: Si la cotización tiene al menos una ubicación, la cobertura de Incendio es obligatoria para esa ubicación. Las demás coberturas son opcionales.

2. **Suma asegurada positiva**: Cada cobertura seleccionada debe tener una `suma_asegurada > 0`. Si el valor es 0 o negativo, la validación rechaza.

3. **Deducible válido**: El deducible puede expresarse como porcentaje (0-100%) o monto absoluto (en COP). El sistema debe validar que el porcentaje no exceda 100% y el monto sea positivo.

4. **Tasa base de Incendio desde plataforma-core-ohs**: La `tasa_base_incendio` se obtiene consultando `GET /v1/tariffs/fire?clave_incendio={ubicacion.giro.clave_incendio}` en plataforma-core-ohs. Si falla la consulta (timeout > 5s, error 4xx, 5xx), el sistema permite entrada manual de la tasa con advertencia amarilla.

5. **Garantías opcionales sub-especificaciones**: Las garantías son selecciones opcionales dentro de una cobertura. Ejemplo: cobertura "Equipo Electrónico" puede incluir garantía "Portátiles". Sin garantías seleccionadas, la cobertura es válida.

6. **Control de concurrencia optimista**: El campo `version` del agregado `cotizacion` se incrementa en cada actualización. El cliente debe incluir `version` en la solicitud PATCH; si no coincide, el servidor retorna HTTP 409.

7. **Coberturas por ubicación**: La estructura `coberturas_por_ubicacion` asocia un array de coberturas y garantías a cada `ubicacion_id` del layout. Ejemplo:
   ```
   cotizacion.coberturas_por_ubicacion[{
     ubicacion_id: "loc-001",
     coberturas: [
       {
         cobertura_id: "cob-incendio",
         nombre: "Incendio",
         suma_asegurada: 1000000,
         deducible: { tipo: "porcentaje", valor: 5 },
         tasa_base: 2.5,
         garantias: ["portátiles", "tablets"]
       },
       ...
     ]
   }]
   ```

8. **No avanzar sin Incendio**: El flujo de cotización no permite avanzar de la pantalla technical-info al cálculo si alguna ubicación no tiene Incendio configurada con suma asegurada válida.

9. **Estampilla de usuario**: Cada actualización registra `usuario_modifico` con el `sub` claim del JWT del token autenticado.

10. **Catálogo de coberturas dinámico**: El catálogo de coberturas disponibles se carga desde plataforma-core-ohs (`GET /v1/coverages`). Los IDs de cobertura (`cobertura_id`) se usan como claves de referencia en la estructura `coberturas_por_ubicacion`.

---

## 2. DISEÑO

### Modelos de Datos (PostgreSQL JSONB)

#### Entidades afectadas
| Entidad | Tabla | Cambios | Descripción |
|---------|-------|---------|-------------|
| `Cotizacion` (JPA) | `cotizaciones` | modificada — agregar columna JSONB `coberturas_por_ubicacion` | Agregado Raíz con array de coberturas por ubicación |
| `CoberturaPorUbicacionDoc` (DTO/Document) | JSONB | nueva | Documento embebido con coberturas y garantías |

#### Entidad JPA — `CotizacionEntity` (extensión)
```java
@Entity
@Table(name = "cotizaciones")
public class CotizacionEntity {
    // ... campos existentes (numero_folio, estado_cotizacion, version, ubicaciones, etc.)

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "coberturas_por_ubicacion", columnDefinition = "jsonb", nullable = false)
    private List<CoberturaPorUbicacionDoc> coberturasPorlubicacion = new ArrayList<>();

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;
}
```

#### Document DTO — `CoberturaPorUbicacionDoc` (JSONB)
```java
// infrastructure/adapter/out/persistence/entity/CoberturaPorUbicacionDoc.java
public class CoberturaPorUbicacionDoc {
    public String ubicacionId;                    // referencia a ubicacion en array ubicaciones
    public List<CoberturaDoc> coberturas;         // array de coberturas para esa ubicación
}

public class CoberturaDoc {
    public String coberturaId;                    // referencia a catálogo (ej. "cob-incendio")
    public String nombre;                         // "Incendio", "Equipo Electrónico", etc.
    public BigDecimal sumaAsegurada;              // > 0
    public DeducibleDoc deducible;                // { tipo, valor }
    public BigDecimal tasaBase;                   // solo para Incendio, null si manual
    public List<String> garantias;                // array de garantia_ids seleccionadas
    public List<GarantiaDetalleDoc> garantiasDetalles;  // detalles expandidos (opcional)
}

public class DeducibleDoc {
    public String tipo;                           // "porcentaje" | "monto"
    public BigDecimal valor;                      // 0-100 si porcentaje, >0 si monto
}

public class GarantiaDetalleDoc {
    public String garantiaId;
    public String nombre;
    public String descripcion;
}
```

#### Entidades de Dominio (puro)
```java
// domain/model/Cobertura.java
public class Cobertura {
    private final String coberturaId;
    private final String nombre;
    private final SumaAsegurada sumaAsegurada;
    private final Deducible deducible;
    private final TasaBase tasaBase;
    private final List<String> garantias;

    public Cobertura(String coberturaId, String nombre, SumaAsegurada sumaAsegurada,
                     Deducible deducible, TasaBase tasaBase, List<String> garantias) {
        this.coberturaId = Objects.requireNonNull(coberturaId);
        this.nombre = Objects.requireNonNull(nombre);
        this.sumaAsegurada = Objects.requireNonNull(sumaAsegurada);
        this.deducible = Objects.requireNonNull(deducible);
        this.tasaBase = tasaBase; // nullable para no-Incendio
        this.garantias = garantias != null ? List.copyOf(garantias) : List.of();
    }

    public boolean esIncendio() {
        return "cob-incendio".equals(coberturaId);
    }

    public void validar() {
        if (sumaAsegurada.valor().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Suma asegurada debe ser > 0");
        }
        deducible.validar();
        if (esIncendio() && tasaBase == null) {
            throw new IllegalArgumentException("Incendio requiere tasa base");
        }
    }
}

public record SumaAsegurada(BigDecimal valor) {
    public SumaAsegurada {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Suma asegurada > 0");
        }
    }
}

public record Deducible(String tipo, BigDecimal valor) {
    public void validar() {
        if ("porcentaje".equals(tipo) && (valor.compareTo(BigDecimal.ZERO) < 0 || valor.compareTo(new BigDecimal("100")) > 0)) {
            throw new IllegalArgumentException("Porcentaje 0-100");
        }
        if ("monto".equals(tipo) && valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Monto > 0");
        }
    }
}

public record TasaBase(BigDecimal valor) {
    public TasaBase {
        if (valor != null && valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Tasa >= 0");
        }
    }
}

// domain/model/Garantia.java
public record Garantia(String garantiaId, String nombre, String descripcion) {}
```

#### Mapper
```java
// infrastructure/adapter/out/persistence/mapper/CoberturasMapper.java
public class CoberturasMapper {
    public List<Cobertura> toDomainList(List<CoberturaDoc> docs) {
        return docs.stream().map(this::toDomain).toList();
    }

    public Cobertura toDomain(CoberturaDoc doc) {
        return new Cobertura(
            doc.coberturaId,
            doc.nombre,
            new SumaAsegurada(doc.sumaAsegurada),
            new Deducible(doc.deducible.tipo, doc.deducible.valor),
            doc.tasaBase != null ? new TasaBase(doc.tasaBase) : null,
            doc.garantias
        );
    }

    public CoberturaDoc toDocument(Cobertura cobertura) {
        CoberturaDoc doc = new CoberturaDoc();
        doc.coberturaId = cobertura.getCoberturaId();
        doc.nombre = cobertura.getNombre();
        doc.sumaAsegurada = cobertura.getSumaAsegurada().valor();
        doc.deducible = new DeducibleDoc();
        doc.deducible.tipo = cobertura.getDeducible().tipo();
        doc.deducible.valor = cobertura.getDeducible().valor();
        doc.tasaBase = cobertura.getTasaBase() != null ? cobertura.getTasaBase().valor() : null;
        doc.garantias = cobertura.getGarantias();
        return doc;
    }
}
```

#### Índices en PostgreSQL
```sql
-- Migración Flyway V##__add_coberturas_por_ubicacion.sql
ALTER TABLE cotizaciones ADD COLUMN coberturas_por_ubicacion jsonb DEFAULT '[]';
CREATE INDEX idx_cotizaciones_coberturas_ubicacion ON cotizaciones USING GIN (coberturas_por_ubicacion);
```

---

### Ports y Adapters (Arquitectura Hexagonal)

#### Output Ports (dominio puro)
```java
// domain/port/out/FireTariffLookupPort.java
public interface FireTariffLookupPort {
    FireTariff obtenerTasaIncendio(String claveIncendio) throws FireTariffNotFoundException;
}

public record FireTariff(String claveIncendio, BigDecimal tasaBase) {}
public class FireTariffNotFoundException extends RuntimeException {}

// domain/port/out/CatalogoCoberturaPort.java
public interface CatalogoCoberturaPort {
    List<CoberturaDefinicion> obtenerCatalogo() throws CatalognoDisponibleException;
}

public record CoberturaDefinicion(String coberturaId, String nombre, boolean obligatoria, List<GarantiaDefinicion> garantias) {}
public record GarantiaDefinicion(String garantiaId, String nombre) {}
public class CatalogoDisponibleException extends RuntimeException {}
```

#### Input Port (casos de uso)
```java
// domain/port/in/GestionCoberturasUseCase.java
public interface GestionCoberturasUseCase {
    Cotizacion guardarCoberturas(String numeroFolio, String ubicacionId, GuardarCoberturasCommand command) throws OptimisticLockException, CoberturaNovalidaException;
}

public record GuardarCoberturasCommand(List<Cobertura> coberturas, Integer version) {}
```

#### HTTP Adapters (clients salientes)
```java
// infrastructure/adapter/out/client/FireTariffHttpAdapter.java
@Component
public class FireTariffHttpAdapter implements FireTariffLookupPort {
    private final RestTemplate restTemplate;

    @Override
    public FireTariff obtenerTasaIncendio(String claveIncendio) {
        try {
            String url = "${plataforma-core-ohs.base-url}/v1/tariffs/fire?clave_incendio=" + claveIncendio;
            FireTariffResponse response = restTemplate.getForObject(url, FireTariffResponse.class);
            return new FireTariff(response.claveIncendio(), new BigDecimal(response.tasaBaseIncendio()));
        } catch (HttpClientErrorException.NotFound e) {
            throw new FireTariffNotFoundException("Clave " + claveIncendio + " no válida");
        } catch (ResourceAccessException e) { // timeout
            throw new RuntimeException("Timeout consultando tarifa incendio", e);
        }
    }
}

public record FireTariffResponse(String claveIncendio, String tasaBaseIncendio) {}

// infrastructure/adapter/out/client/CatalogoCoberturaHttpAdapter.java
@Component
public class CatalogoCoberturaHttpAdapter implements CatalogoCoberturaPort {
    @Override
    public List<CoberturaDefinicion> obtenerCatalogo() {
        try {
            String url = "${plataforma-core-ohs.base-url}/v1/coverages";
            CoberturaDefinicion[] coberturas = restTemplate.getForObject(url, CoberturaDefinicion[].class);
            return Arrays.asList(coberturas);
        } catch (Exception e) {
            throw new CatalogoDisponibleException("No se pudo obtener catálogo de coberturas", e);
        }
    }
}
```

### API Endpoints

#### plataforma-core-ohs

##### GET /v1/coverages
- **Descripción**: Devuelve el catálogo completo de coberturas disponibles.
- **Auth requerida**: sí (token de servicio interno).
- **Response 200**:
  ```json
  [
    {
      "coberturaId": "cob-incendio",
      "nombre": "Incendio",
      "descripcion": "Cobertura por daños por incendio accidental",
      "obligatoria": true,
      "garantias": [{ "garantiaId": "gar-principal", "nombre": "Principal" }]
    },
    {
      "coberturaId": "cob-equipo-electronico",
      "nombre": "Equipo Electrónico",
      "obligatoria": false,
      "garantias": [
        { "garantiaId": "gar-portatiles", "nombre": "Portátiles" },
        { "garantiaId": "gar-tablets", "nombre": "Tablets" }
      ]
    }
  ]
  ```
- **Response 503**: catálogo no disponible.

##### GET /v1/tariffs/fire?clave_incendio={clave}
- **Descripción**: Obtiene tasa base de Incendio para una clave de giro.
- **Auth requerida**: sí.
- **Query Parameters**: `clave_incendio` (obligatorio).
- **Response 200**:
  ```json
  {
    "claveIncendio": "REST01",
    "tasaBaseIncendio": "2.5"
  }
  ```
- **Response 404**: Clave no válida.
- **Response 503**: Servicio no disponible.

---

#### plataforma-danos-back (Spring Boot REST Controller)

##### PATCH /api/v1/cotizaciones/{numero_folio}/ubicaciones/{ubicacion_id}/coberturas
```java
@PatchMapping("/{numeroFolio}/ubicaciones/{ubicacionId}/coberturas")
@PreAuthorize("hasRole('EJECUTIVO_CUENTA')")
public ResponseEntity<CotizacionResponse> guardarCoberturas(
    @PathVariable String numeroFolio,
    @PathVariable String ubicacionId,
    @RequestBody @Valid GuardarCoberturasRequest request,
    @AuthenticationPrincipal JwtTokenProvider token
) {
    GuardarCoberturasCommand command = new GuardarCoberturasCommand(
        request.coberturas().stream()
            .map(c -> new Cobertura(c.coberturaId(), c.nombre(), 
                new SumaAsegurada(c.sumaAsegurada()), 
                new Deducible(c.deducible().tipo(), c.deducible().valor()),
                c.tasaBase() != null ? new TasaBase(c.tasaBase()) : null,
                c.garantias()))
            .toList(),
        request.version()
    );
    
    Cotizacion cotizacion = gestionCoberturasService.guardarCoberturas(
        numeroFolio, ubicacionId, command
    );
    
    // Si es primer guardado de coberturas y estado es BORRADOR → transicionar a EN_PROCESO
    if (cotizacion.getEstadoCotizacion() == EstadoCotizacion.BORRADOR) {
        cotizacion.transicionarAEnProceso();
        repositoryPort.guardar(cotizacion);
    }
    
    return ResponseEntity.ok(cotizacionMapper.toResponse(cotizacion));
}
```

**Request:**
```json
{
  "version": 5,
  "coberturas": [
    {
      "coberturaId": "cob-incendio",
      "nombre": "Incendio",
      "sumaAsegurada": 1500000,
      "deducible": { "tipo": "porcentaje", "valor": 5 },
      "tasaBase": 2.5,
      "garantias": []
    },
    {
      "coberturaId": "cob-equipo-electronico",
      "nombre": "Equipo Electrónico",
      "sumaAsegurada": 500000,
      "deducible": { "tipo": "monto", "valor": 25000 },
      "tasaBase": null,
      "garantias": ["gar-portatiles", "gar-tablets"]
    }
  ]
}
```

**Response 200:**
```json
{
  "numeroFolio": "COT-000123",
  "estadoCotizacion": "EN_PROCESO",
  "version": 6,
  "coberturasPorlubicacion": [
    {
      "ubicacionId": "550e8400-e29b-41d4-a716-446655440000",
      "coberturas": [...]
    }
  ],
  "updatedAt": "2026-04-19T15:45:00Z"
}
```

**Responses:**
- 200: Coberturas guardadas, agregado versión+1, posible transición a EN_PROCESO
- 400: Suma ≤ 0, deducible % > 100%, estructura inválida
- 401: Token ausente/inválido
- 404: Cotización o ubicación no encontrada
- 409: Conflicto de versión (optimistic locking)
- 422: Incendio faltante en ubicación, clave incendio inexistente
- 503: plataforma-core-ohs no disponible

##### GET /api/v1/cotizaciones/{numero_folio}/coberturas-catalogo
```java
@GetMapping("/{numeroFolio}/coberturas-catalogo")
@PreAuthorize("hasRole('EJECUTIVO_CUENTA')")
public ResponseEntity<List<CatalogoCoberturaResponse>> obtenerCatalogo(
    @PathVariable String numeroFolio,
    @AuthenticationPrincipal JwtTokenProvider token
) {
    List<CoberturaDefinicion> definiciones = catalogoCoberturaService.obtenerCatalogo();
    return ResponseEntity.ok(
        definiciones.stream()
            .map(d -> new CatalogoCoberturaResponse(d.coberturaId(), d.nombre(), d.obligatoria(), 
                d.garantias().stream()
                    .map(g -> new GarantiaResponse(g.garantiaId(), g.nombre()))
                    .toList()))
            .toList()
    );
}
```

**Response 200:**
```json
[
  {
    "coberturaId": "cob-incendio",
    "nombre": "Incendio",
    "obligatoria": true,
    "garantias": [{ "garantiaId": "gar-principal", "nombre": "Principal" }]
  },
  {
    "coberturaId": "cob-equipo-electronico",
    "nombre": "Equipo Electrónico",
    "obligatoria": false,
    "garantias": [
      { "garantiaId": "gar-portatiles", "nombre": "Portátiles" },
      { "garantiaId": "gar-tablets", "nombre": "Tablets" }
    ]
  }
]
```

**Responses:**
- 200: Catálogo cargado (puede estar cacheado)
- 401: Token ausente/inválido
- 503: No se pudo cargar catálogo desde plataforma-core-ohs

---

### Diseño Frontend (Angular 19 + Signals)

#### Componentes nuevos (Standalone)
| Componente | Archivo | Inputs | Outputs | Descripción |
|------------|---------|--------|---------|-------------|
| `TechnicalInfoPageComponent` | `src/app/ui/quotes/pages/technical-info.page.ts` | `folio: Signal<string>` | navegación | Página principal `/quotes/{folio}/technical-info` |
| `CoberturasTablaComponent` | `src/app/ui/quotes/components/coberturas-tabla.component.ts` | `ubicaciones: Signal<Ubicacion[]>`, `catalogo: Signal<CoberturaDefinicion[]>`, `loading: Signal<boolean>` | `guardar` | Tabla con filas editable de coberturas por ubicación |
| `CoberturaRowComponent` | `src/app/ui/quotes/components/cobertura-row.component.ts` | `cobertura: Cobertura`, `ubicacion: Ubicacion`, `garantias: GarantiaDefinicion[]` | `cambio` | Fila dumb de cobertura con inputs suma/deducible/garantías |
| `SumaAseguradaInputComponent` | `src/app/ui/quotes/components/suma-asegurada-input.component.ts` | `value: Signal<BigDecimal>`, `error: Signal<string \| null>` | `change` | Input numérico con validación y formato COP |
| `DeducibleInputComponent` | `src/app/ui/quotes/components/deducible-input.component.ts` | `deducible: Signal<Deducible>` | `change` | Tabs porcentaje/monto + input |
| `TasaIncendioDisplayComponent` | `src/app/ui/quotes/components/tasa-incendio-display.component.ts` | `tasaBase: Signal<BigDecimal \| null>`, `esManual: Signal<boolean>` | `change` | Display automático con fallback manual |
| `GarantiasChecklistComponent` | `src/app/ui/quotes/components/garantias-checklist.component.ts` | `garantias: Signal<GarantiaDefinicion[]>`, `seleccionadas: Signal<string[]>` | `seleccionar` | Checkboxlist de garantías para una cobertura |
| `ConflictoVersionModalComponent` | `src/app/ui/quotes/components/conflicto-version-modal.component.ts` | `isOpen: Signal<boolean>`, `serverVersion: Signal<number>` | `recargar, descartar` | Modal de conflicto 409 |

#### Página principal
```typescript
// src/app/ui/quotes/pages/technical-info.page.ts
@Component({
  selector: 'app-technical-info-page',
  standalone: true,
  imports: [
    CommonModule,
    CoberturasTablaComponent,
    ConflictoVersionModalComponent
  ],
  template: `
    <div class="technical-info-page">
      <h1>Información Técnica y Coberturas</h1>
      
      <div *ngIf="loadingCatalogo()" class="spinner">Cargando catálogo...</div>
      <div *ngIf="errorCatalogo()" class="error-banner">
        {{ errorCatalogo() }}
        <button (click)="recargarCatalogo()">Reintentar</button>
      </div>

      <app-coberturas-tabla 
        [ubicaciones]="ubicaciones()" 
        [catalogo]="catalogoCoberturas()"
        [loading]="guardandoCoberturas()"
        (guardar)="guardarCoberturasUbicacion($event)" />

      <app-conflicto-version-modal 
        [isOpen]="conflictoVersion()"
        [serverVersion]="serverVersionConflicto()"
        (recargar)="resolverConflictoRecarga()"
        (descartar)="resolverConflictoDescarte()" />

      <div class="actions">
        <button (click)="irAtras()">Atrás</button>
        <button [disabled]="!puedeAvanzar()" (click)="irProximo()">Siguiente</button>
      </div>
    </div>
  `
})
export class TechnicalInfoPageComponent implements OnInit {
  private router = inject(Router);
  private route = inject(ActivatedRoute);
  private coberturasUseCase = inject(CoberturasUseCase);
  private ubicacionesUseCase = inject(CrearUbicacionUseCase);

  folio = signal<string>('');
  ubicaciones = signal<Ubicacion[]>([]);
  catalogoCoberturas = signal<CoberturaDefinicion[]>([]);
  
  loadingCatalogo = signal(false);
  errorCatalogo = signal<string | null>(null);
  guardandoCoberturas = signal(false);
  conflictoVersion = signal(false);
  serverVersionConflicto = signal(0);

  puedeAvanzar = computed(() =>
    this.ubicaciones().every(u => 
      u.coberturas && u.coberturas.some(c => c.coberturaId === 'cob-incendio')
    )
  );

  ngOnInit() {
    this.folio.set(this.route.snapshot.paramMap.get('folio') || '');
    this.cargarUbicacionesYCatalogo();
  }

  cargarUbicacionesYCatalogo() {
    // Cargar ubicaciones
    this.ubicacionesUseCase.listar(this.folio()).subscribe(
      ubicaciones => this.ubicaciones.set(ubicaciones)
    );

    // Cargar catálogo
    this.loadingCatalogo.set(true);
    this.coberturasUseCase.obtenerCatalogo(this.folio()).subscribe({
      next: (catalogo) => this.catalogoCoberturas.set(catalogo),
      error: (err) => this.errorCatalogo.set('Error cargando catálogo'),
      finalize: () => this.loadingCatalogo.set(false)
    });
  }

  guardarCoberturasUbicacion(event: { ubicacionId: string; coberturas: Cobertura[]; version: number }) {
    this.guardandoCoberturas.set(true);
    this.coberturasUseCase.guardar(this.folio(), event.ubicacionId, event.coberturas, event.version).subscribe({
      next: (cotizacion) => {
        this.ubicaciones.set(cotizacion.ubicaciones);
        // Toast de éxito
      },
      error: (err) => this.manejarErrorGuardar(err),
      finalize: () => this.guardandoCoberturas.set(false)
    });
  }

  private manejarErrorGuardar(err: HttpErrorResponse) {
    if (err.status === 409) {
      this.serverVersionConflicto.set(err.error.version);
      this.conflictoVersion.set(true);
    } else {
      // Mostrar snackbar de error
    }
  }

  resolverConflictoRecarga() {
    this.cargarUbicacionesYCatalogo();
    this.conflictoVersion.set(false);
  }

  resolverConflictoDescarte() {
    this.conflictoVersion.set(false);
  }

  recargarCatalogo() {
    this.cargarUbicacionesYCatalogo();
  }

  irAtras() {
    this.router.navigate(['/quotes', this.folio(), 'locations']);
  }

  irProximo() {
    this.router.navigate(['/quotes', this.folio(), 'calculation']);
  }
}
```

#### Use Cases (Application Layer)
```typescript
// src/app/application/quotes/coberturas.usecase.ts
@Injectable({ providedIn: 'root' })
export class CoberturasUseCase {
  private repo = inject(CoberturasHttpRepository);

  obtenerCatalogo(folio: string): Observable<CoberturaDefinicion[]> {
    return this.repo.obtenerCatalogo(folio);
  }

  guardar(folio: string, ubicacionId: string, coberturas: Cobertura[], version: number): Observable<Cotizacion> {
    return this.repo.guardar(folio, ubicacionId, { coberturas, version });
  }
}
```

#### HTTP Repository (Infrastructure)
```typescript
// src/app/infrastructure/quotes/coberturas-http.repository.ts
@Injectable({ providedIn: 'root' })
export class CoberturasHttpRepository {
  private http = inject(HttpClient);
  private baseUrl = `${environment.apiUrl}/api/v1/cotizaciones`;

  obtenerCatalogo(folio: string): Observable<CoberturaDefinicion[]> {
    return this.http.get<CoberturaDefinicion[]>(
      `${this.baseUrl}/${folio}/coberturas-catalogo`
    );
  }

  guardar(folio: string, ubicacionId: string, payload: { coberturas: Cobertura[]; version: number }): Observable<Cotizacion> {
    return this.http.patch<Cotizacion>(
      `${this.baseUrl}/${folio}/ubicaciones/${ubicacionId}/coberturas`,
      payload
    ).pipe(
      catchError((err: HttpErrorResponse) => {
        if (err.status === 409) {
          err.error.version = err.error.version || payload.version + 1; // si no viene version, asumir +1
        }
        throw err;
      })
    );
  }
}
```

#### Domain Models
```typescript
// src/app/domain/quotes/model/cobertura.model.ts
export interface Cotizacion {
  numeroFolio: string;
  estadoCotizacion: 'BORRADOR' | 'EN_PROCESO' | 'CALCULADA';
  version: number;
  ubicaciones: Ubicacion[];
  coberturasPorlubicacion: CoberturaPorUbicacion[];
  updatedAt: string;
}

export interface CoberturaPorUbicacion {
  ubicacionId: string;
  coberturas: Cobertura[];
}

export interface Cobertura {
  coberturaId: string;
  nombre: string;
  sumaAsegurada: number;
  deducible: Deducible;
  tasaBase?: number;
  garantias: string[];
}

export interface Deducible {
  tipo: 'porcentaje' | 'monto';
  valor: number;
}

export interface CoberturaDefinicion {
  coberturaId: string;
  nombre: string;
  obligatoria: boolean;
  garantias: GarantiaDefinicion[];
}

export interface GarantiaDefinicion {
  garantiaId: string;
  nombre: string;
}
```

#### Validación de cliente (Directive)
```typescript
// src/app/core/directives/suma-asegurada.directive.ts
@Directive({
  selector: '[appSumaAsegurada]',
  standalone: true
})
export class SumaAseguradaDirective {
  @HostListener('input', ['$event']) onInput(event: KeyboardEvent) {
    const input = event.target as HTMLInputElement;
    input.value = input.value.replace(/\D/g, '').slice(0, 15); // máximo 999,999,999
  }
}
```

#### Notas de Implementación Frontend

- Usar **Signals** para estado reactivo de catálogo, ubicaciones, coberturas
- `computed()` para `puedeAvanzar()` — valida que todas ubicaciones tengan Incendio
- Componentes dumb (`CoberturaRowComponent`) reciben datos via @Input, emiten cambios via @Output
- Tabla editable inline con fila por ubicación × cobertura
- Capturar error 409 en HTTP repository, propagar a componente página
- Modal de conflicto muestra opción de "Recarga" (obteniendo versión actual) o "Descarte"
- Timeout en consulta tasa incendio: si falla, permitir entrada manual con advertencia amarilla (clase CSS `.warning`)
- Toast/snackbar al guardar coberturas: "Coberturas guardadas para [ubicación]"
- Design system: usar clase `.data-table` para tabla, `.loc-chip` para chips de ubicación
- Validación inline en tiempo real: suma > 0, deducible % ≤ 100%
- `takeUntilDestroyed()` en todas las suscripciones

---

## 3. LISTA DE TAREAS

> Checklist accionable. Marcar `[x]` al completar. QA monitorea progreso.

### Backend — plataforma-danos-back (Java 21 + Spring Boot 3.4)

#### Implementación — Dominio
- [ ] Crear `domain/model/Cobertura.java` (clase con validaciones)
- [ ] Crear `domain/model/vo/SumaAsegurada.java` value object con validación > 0
- [ ] Crear `domain/model/vo/Deducible.java` record con tipo (porcentaje|monto) y validación
- [ ] Crear `domain/model/vo/TasaBase.java` record (nullable)
- [ ] Crear `domain/model/Garantia.java` record
- [ ] Crear `domain/model/enum/TipoCobertura.java` (INCENDIO, EQUIPO_ELECTRONICO, RC, etc.)
- [ ] Crear `domain/port/out/FireTariffLookupPort.java` interface
- [ ] Crear `domain/port/out/CatalogoCoberturaPort.java` interface
- [ ] Crear `domain/port/in/GestionCoberturasUseCase.java` interface

#### Implementación — Service
- [ ] Crear `domain/service/GestionCoberturasService.java` (implementa use case)
  - Validar suma > 0, deducible válido, Incendio obligatoria si hay ubicaciones
  - Consumir `FireTariffLookupPort` para obtener tasa automática
  - Manejo de excepciones: `FireTariffNotFoundException` → 422, timeout → 503
  - Incrementar version en PATCH
  - Detectar transición BORRADOR → EN_PROCESO
- [ ] Crear `domain/service/CoberturaCatalogService.java`
  - Consumir `CatalogoCoberturaPort` con caché simple (LRU cache o Caffeine)

#### Implementación — Persistencia
- [ ] Extender `CotizacionEntity.java`: agregar `@JdbcTypeCode(SqlTypes.JSON) List<CoberturaPorUbicacionDoc> coberturasPorlubicacion`
- [ ] Crear `CoberturaPorUbicacionDoc.java`, `CoberturaDoc.java`, `DeducibleDoc.java` (POJOs planos)
- [ ] Crear `infrastructure/adapter/out/persistence/mapper/CoberturasMapper.java`
- [ ] Crear método en `CotizacionJpaRepository` si es necesario (probablemente no, update directo JSONB)
- [ ] Flyway migration `V##__add_coberturas_por_ubicacion.sql`:
  ```sql
  ALTER TABLE cotizaciones ADD COLUMN coberturas_por_ubicacion jsonb DEFAULT '[]';
  CREATE INDEX idx_cotizaciones_coberturas_ubicacion ON cotizaciones USING GIN (coberturas_por_ubicacion);
  ```

#### Implementación — HTTP Clients
- [ ] Crear `infrastructure/adapter/out/client/FireTariffHttpAdapter.java` (implementa `FireTariffLookupPort`)
  - Usar `RestTemplate` con timeout 5s
  - Capturar `HttpClientErrorException.NotFound` → `FireTariffNotFoundException`
  - Capturar timeout/5xx → `RuntimeException`
- [ ] Crear `infrastructure/adapter/out/client/CatalogoCoberturaHttpAdapter.java` (implementa `CatalogoCoberturaPort`)
  - Usar `RestTemplate` con caché LRU
  - Capturar errores → `CatalogoDisponibleException`
- [ ] Registrar en `application.properties`:
  ```properties
  plataforma-core-ohs.base-url=http://localhost:9091
  plataforma-core-ohs.timeout=5000
  ```

#### Implementación — Controller & DTOs
- [ ] Crear `infrastructure/adapter/in/web/dto/GuardarCoberturasRequest.java` record
- [ ] Crear `infrastructure/adapter/in/web/dto/CoberturaRequest.java`, `DeducibleRequest.java` records
- [ ] Crear `infrastructure/adapter/in/web/dto/CatalogoCoberturaResponse.java`, `GarantiaResponse.java` records
- [ ] Extender `CotizacionController.java`:
  - `PATCH /{numeroFolio}/ubicaciones/{ubicacionId}/coberturas` → 200 OK (capturar `OptimisticLockingFailureException` → 409)
  - `GET /{numeroFolio}/coberturas-catalogo` → 200 OK
  - `@PreAuthorize("hasRole('EJECUTIVO_CUENTA')")` en ambos
- [ ] Actualizar `GlobalExceptionHandler.java`:
  - `FireTariffNotFoundException` → 422 RFC 7807
  - `CatalogoDisponibleException` → 503 RFC 7807
  - `SumaAsegurada.IllegalArgumentException` → 400 RFC 7807

#### Tests Backend — JUnit 5 + Mockito

**Domain Service Tests**
- [ ] `GestionCoberturasServiceTest.java`:
  - `test_guardarCoberturas_exitoso_incrementaVersion()` — happy path
  - `test_guardarCoberturas_sumaInvalida_lanzaIllegalArgumentException()` — SumaAsegurada validation
  - `test_guardarCoberturas_incendioAusente_lanzaIllegalArgumentException()` — Incendio obligatoria
  - `test_guardarCoberturas_deduciblePorcentajeInvalido_lanzaException()` — Deducible > 100%
  - `test_guardarCoberturas_tasaIncendioTimeout_lanzaRuntimeException()` — timeout
  - `test_guardarCoberturas_tariffNotFound_lanzaFireTariffNotFoundException()` — 404 de core-ohs
  - `test_obtenerCatalogo_conCache_noReconsulta()` — cache funciona
  - Usar `@ExtendWith(MockitoExtension.class)` sin Spring context

**JPA Adapter Tests (@DataJpaTest)**
- [ ] `CoberturasJpaAdapterTest.java`:
  - `test_guardarCoberturas_persisteJSONBCorrectamente()` — serialización JSONB
  - `test_findCoberturasPorlubicacion_retornaEstructuraCorrecta()` — deserialización JSONB
  - `test_versionIncrementa_alActualizar()` — `@Version` de JPA

**Controller Tests (@WebMvcTest)**
- [ ] `CoberturasControllerTest.java`:
  - `test_patchCoberturas_sinAutenticacion_retorna401()` — @PreAuthorize
  - `test_patchCoberturas_sumaInvalida_retorna400()` — validation + RFC 7807
  - `test_patchCoberturas_exitoso_retorna200()` — happy path
  - `test_patchCoberturas_versionMismatch_retorna409()` — OptimisticLocking capturado
  - `test_patchCoberturas_incendioAusente_retorna422()` — negocio bloqueado
  - `test_getCatalogo_exitoso_retorna200()` — catálogo
  - `test_getCatalogo_coreOhsIndisponible_retorna503()` — error cascada

### Frontend — cotizador-danos-web (Angular 19)

#### Implementación — Models & Ports
- [ ] Crear `src/app/domain/quotes/model/cobertura.model.ts`:
  ```typescript
  export interface Cotizacion { ... coberturasPorlubicacion: CoberturaPorUbicacion[] }
  export interface CoberturaPorUbicacion { ubicacionId, coberturas: Cobertura[] }
  export interface Cobertura { coberturaId, nombre, sumaAsegurada, deducible, tasaBase, garantias }
  export interface CoberturaDefinicion { coberturaId, nombre, obligatoria, garantias }
  ```

#### Implementación — Use Cases
- [ ] Crear `src/app/application/quotes/coberturas.usecase.ts` @Injectable
  - `obtenerCatalogo(folio): Observable<CoberturaDefinicion[]>`
  - `guardar(folio, ubicacionId, coberturas, version): Observable<Cotizacion>`

#### Implementación — HTTP Repository
- [ ] Crear `src/app/infrastructure/quotes/coberturas-http.repository.ts` @Injectable
  - GET, PATCH con mapeo de errores
  - Capturar 409 → preservar version en error object

#### Implementación — Componentes
- [ ] `src/app/ui/quotes/pages/technical-info.page.ts`:
  - Standalone component con `signal`, `computed`
  - Carga ubicaciones y catálogo en `ngOnInit()` via use cases
  - Emit `puedeAvanzar = computed(() => ubicaciones.every(...)` con Incendio validación
  - Botón "Siguiente" `[disabled]="!puedeAvanzar()"`
  - Manejo de 409 → mostrar modal conflicto

- [ ] `src/app/ui/quotes/components/coberturas-tabla.component.ts`:
  - Input: `ubicaciones: Signal<Ubicacion[]>`, `catalogo: Signal<CoberturaDefinicion[]>`
  - Output: `guardar` EventEmitter con `{ ubicacionId, coberturas, version }`
  - Tabla editable con fila por ubicación × (seleccionar coberturas)
  - Template: usar clase `.data-table` del design system

- [ ] `src/app/ui/quotes/components/cobertura-row.component.ts`:
  - Input: `cobertura: Cobertura`, `ubicacion: Ubicacion`, `garantias: GarantiaDefinicion[]`
  - Output: `cambio` EventEmitter
  - Fila dumb con inputs suma/deducible/garantías inline
  - Validación en cliente: suma > 0, deducible % ≤ 100%

- [ ] `src/app/ui/quotes/components/suma-asegurada-input.component.ts`:
  - Input: `value: Signal<number>`, `error: Signal<string | null>`
  - Output: `change` EventEmitter
  - Formato moneda COP, max 15 dígitos
  - Validación inline: > 0

- [ ] `src/app/ui/quotes/components/deducible-input.component.ts`:
  - Input: `deducible: Signal<Deducible>`
  - Output: `change` EventEmitter
  - Tabs/dropdown: "Porcentaje" / "Monto"
  - Validación: porcentaje 0-100, monto > 0

- [ ] `src/app/ui/quotes/components/tasa-incendio-display.component.ts`:
  - Input: `tasaBase: Signal<number | null>`, `esManual: Signal<boolean>`, `loading: Signal<boolean>`
  - Output: `change` EventEmitter
  - Si `tasaBase != null && !esManual`: display readonly
  - Si `tasaBase == null || esManual`: input editable con class `.warning`

- [ ] `src/app/ui/quotes/components/garantias-checklist.component.ts`:
  - Input: `garantias: Signal<GarantiaDefinicion[]>`, `seleccionadas: Signal<string[]>`
  - Output: `seleccionar` EventEmitter
  - Checkboxlist con mensaje "Sin garantías disponibles" si vacío

- [ ] `src/app/ui/quotes/components/conflicto-version-modal.component.ts`:
  - Input: `isOpen: Signal<boolean>`, `serverVersion: Signal<number>`
  - Output: `recargar, descartar` EventEmitter
  - Modal con botones "Recargar" | "Descartar"

#### Implementación — Directivas & Pipes
- [ ] `src/app/core/directives/suma-asegurada.directive.ts`:
  - @HostListener input: filtra no-dígitos, max 15 caracteres
- [ ] `src/app/core/pipes/moneda.pipe.ts`: formato COP

#### Implementación — Rutas
- [ ] `src/app/app-routing.module.ts` o `app.config.ts`:
  - Route `/quotes/:folio/technical-info` → `TechnicalInfoPageComponent`
  - Guard: reutilizar existente para autenticación

#### Tests Frontend — Jest + TestBed

**Componentes**
- [ ] `technical-info.page.spec.ts`:
  - `should load ubicaciones and catalogo on init`
  - `should disable siguiente button when no incendio in ubicacion`
  - `should navigate to /calculation on irProximo`
  - `should handle 409 error and show conflicto modal`

- [ ] `coberturas-tabla.component.spec.ts`:
  - `should render table with ubicaciones as rows`
  - `should emit guardar when button clicked`
  - `should show validation errors for invalid coberturas`

- [ ] `cobertura-row.component.spec.ts`:
  - `should validate suma > 0`
  - `should validate deducible % <= 100`
  - `should emit cambio on input`

- [ ] `suma-asegurada-input.component.spec.ts`:
  - `should filter non-digits`
  - `should format as COP currency`
  - `should emit change on valid input`

- [ ] `deducible-input.component.spec.ts`:
  - `should toggle between porcentaje and monto tabs`
  - `should validate porcentaje range 0-100`
  - `should emit change on valid input`

- [ ] `tasa-incendio-display.component.spec.ts`:
  - `should display readonly if tasaBase exists`
  - `should show input if tasaBase null`
  - `should show warning class if manual`

- [ ] `garantias-checklist.component.spec.ts`:
  - `should render checklist of garantias`
  - `should emit seleccionar on toggle`

**Use Cases**
- [ ] `coberturas.usecase.spec.ts`:
  - `obtenerCatalogo should call repository`
  - `guardar should call repository with version`

### QA — Test Plan

#### Criterios Gherkin
- [ ] `/gherkin-case-generator` para HU-01 a HU-05 (5 historias × 3 criterios promedio)

#### Riesgo ASD (Seguridad, Disponibilidad, Integridad)
- [ ] `/risk-identifier` → matriz ASD:
  - **Seguridad**: autenticación JWT, @PreAuthorize, encapsulación coberturas
  - **Disponibilidad**: timeout 5s core-ohs, fallback manual tasa, caché catálogo
  - **Integridad**: optimistic locking (version), validación Incendio en 2 capas, SumaAsegurada > 0

#### Test Coverage
- [ ] Backend: >= 80% en `domain/service/`, `adapter/out/`
- [ ] Frontend: >= 80% en use cases, componentes principales
- [ ] **Cobertura de criterios**: cada CRITERIO-X tiene test case

#### Validaciones Funcionales
- [ ] Guardar Incendio con suma válida → persiste, versión+1, estado → EN_PROCESO si BORRADOR
- [ ] Guardar múltiples coberturas con garantías → estructura JSONB correcta
- [ ] Intenta guardar suma ≤ 0 → error 400 con detail claro
- [ ] Intenta guardar deducible % > 100 → error 400
- [ ] Intenta avanzar sin Incendio en ubicación → botón "Siguiente" deshabilitado, tooltip visible
- [ ] Consulta tasa incendio válida → obtiene automáticamente, no permite manual
- [ ] Timeout consulta tasa (>5s) → permite entrada manual con advertencia amarilla
- [ ] Clave incendio inexistente → error 422 "Clave de incendio no válida para este giro"
- [ ] Conflicto versión (409) → modal aparece, opciones "Recarga" (obtiene v actual) o "Descarte"
- [ ] Catálogo cargado correctamente → Incendio pre-seleccionada, obligatoria no deseleccionable

#### Integración
- [ ] Flujo completo: folio (SPEC-002) → datos generales (SPEC-003) → ubicaciones (SPEC-004) → **coberturas (SPEC-005)** → cálculo (SPEC-006)
- [ ] Persistencia: reabrir `/technical-info` muestra coberturas guardadas
- [ ] Auth: solo EJECUTIVO_CUENTA; sin token → 401
- [ ] RFC 7807: todos los errores retornan problem details
- [ ] Caché: catálogo se carga 1 sola vez per sesión (verificar con profiling)

#### Performance
- [ ] PATCH guardar coberturas: < 3s (incluyendo persistencia + transición estado)
- [ ] GET catálogo: < 500ms (caché)
- [ ] Frontend: sin memory leaks (takeUntilDestroyed, signal cleanup)

#### Estado Final
- [ ] Actualizar frontmatter: `status: IMPLEMENTED` cuando todo esté completo y testeado

