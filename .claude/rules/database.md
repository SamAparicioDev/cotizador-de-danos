---
description: Reglas de acceso a datos para este proyecto (PostgreSQL + Spring Data JPA + Flyway + Arquitectura Hexagonal). Se aplica automáticamente a archivos de entidades, repositorios y migraciones.
paths:
  - "**/entity/**"
  - "**/entities/**"
  - "**/repository/**"
  - "**/repositories/**"
  - "**/dto/**"
  - "**/migration/**"
  - "**/migrations/**"
  - "db/migration/**"
---

# Reglas de Base de Datos — PostgreSQL + Spring Data JPA + Flyway (Hexagonal)

## Stack aprobado

- **PostgreSQL 16+** — base de datos principal
- **Spring Data JPA** (Hibernate 6) — ORM y acceso a datos
- **Flyway** — migraciones versionadas (`db/migration/V__*.sql`)
- **HikariCP** — pool de conexiones (incluido en Spring Boot)
- **JSONB** — tipo PostgreSQL para arrays semi-estructurados del dominio

**Prohibido:** MongoDB, Redis, Motor, PyMongo, SQLite, MySQL, H2 en producción, Liquibase.

## Modelo Híbrido: Columnas + JSONB

El agregado `cotizacion` usa columnas estructuradas para campos con relaciones y `JSONB` para arrays de dominio complejos:

```sql
-- Columnas estructuradas: relaciones, filtros frecuentes, índices
-- JSONB: arrays que se consultan y actualizan como unidad (ubicaciones, coberturas, finanzas)

CREATE TABLE cotizaciones (
    id                       UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    numero_folio             VARCHAR(20) UNIQUE NOT NULL,
    estado_cotizacion        VARCHAR(20) NOT NULL DEFAULT 'BORRADOR',
    version                  INTEGER NOT NULL DEFAULT 1,
    agente_id                UUID REFERENCES agents(id),
    -- JSONB para arrays de dominio
    datos_asegurado          JSONB,
    ubicaciones              JSONB NOT NULL DEFAULT '[]',
    coberturas_por_ubicacion JSONB NOT NULL DEFAULT '[]',
    finanzas                 JSONB,
    created_at               TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at               TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
```

## Entidades JPA (patrón obligatorio)

```java
// entity/Cotizacion.java
@Entity
@Table(name = "cotizaciones")
public class Cotizacion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "numero_folio", unique = true, nullable = false)
    private String numeroFolio;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_cotizacion", nullable = false)
    private EstadoCotizacion estadoCotizacion;

    @Version  // optimistic locking automático de JPA
    private Integer version;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agente_id")
    private Agent agente;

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

## Optimistic Locking

Usar `@Version` de JPA — Spring Data lanza `OptimisticLockingFailureException` automáticamente si el `version` no coincide. Capturar en `@RestControllerAdvice` y retornar HTTP 409.

```java
@ExceptionHandler(OptimisticLockingFailureException.class)
public ResponseEntity<ProblemDetail> handleConflict(HttpServletRequest req) {
    ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.CONFLICT);
    pd.setDetail("El documento fue modificado por otro usuario. Recargue e intente de nuevo.");
    pd.setProperty("instance", req.getRequestURI());
    return ResponseEntity.status(HttpStatus.CONFLICT)
            .contentType(MediaType.valueOf("application/problem+json"))
            .body(pd);
}
```

## Migraciones Flyway (obligatorio)

- Ubicación: `src/main/resources/db/migration/`
- Nomenclatura: `V{número}__{descripcion_snake_case}.sql`
- Cada cambio de esquema = un archivo nuevo (nunca editar migraciones ya aplicadas)

```
V1__create_agents_table.sql
V2__create_zip_codes_table.sql
V3__create_fire_tariffs_table.sql
V4__create_zone_factors_table.sql
V5__create_cotizaciones_table.sql
V6__create_idempotency_keys_table.sql
```

## Idempotencia (SPEC-002)

```sql
-- V6__create_idempotency_keys_table.sql
CREATE TABLE idempotency_keys (
    key         VARCHAR(36) PRIMARY KEY,
    response    JSONB NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Cleanup automático: job scheduled cada hora elimina registros > 24h
-- Implementar con @Scheduled(cron = "0 0 * * * *") en Spring
```

## Folio Secuencial (SPEC-002)

Usar una `SEQUENCE` nativa de PostgreSQL — atómica por diseño, sin colisiones:

```sql
-- Parte de la migración de cotizaciones
CREATE SEQUENCE folio_sequence START 1 INCREMENT 1;
```

```java
// En el service, al crear cotización:
String folio = "COT-" + String.format("%06d", nextFolioValue());

// En el repository:
@Query(value = "SELECT nextval('folio_sequence')", nativeQuery = true)
Long nextFolioValue();
```

## Repositorios y Adaptadores (patrón hexagonal obligatorio)

La capa de persistencia tiene dos artefactos distintos:

1. **Output Port** (en `domain/port/out/`) — interfaz pura sin Spring/JPA:
```java
// domain/port/out/CotizacionRepositoryPort.java
public interface CotizacionRepositoryPort {
    Optional<Cotizacion> findByFolio(String folio);
    Cotizacion save(Cotizacion cotizacion);
}
```

2. **JPA Repository** (en `infrastructure/adapter/out/persistence/repository/`) — Spring Data:
```java
// infrastructure/adapter/out/persistence/repository/CotizacionJpaRepository.java
public interface CotizacionJpaRepository extends JpaRepository<CotizacionEntity, UUID> {
    Optional<CotizacionEntity> findByNumeroFolio(String numeroFolio);

    @Query(value = "SELECT nextval('folio_sequence')", nativeQuery = true)
    Long nextFolioValue();
}
```

3. **JPA Adapter** (en `infrastructure/adapter/out/persistence/`) — implementa el port:
```java
// infrastructure/adapter/out/persistence/CotizacionJpaAdapter.java
@Component
public class CotizacionJpaAdapter implements CotizacionRepositoryPort {
    private final CotizacionJpaRepository jpaRepository;
    private final CotizacionMapper mapper;

    @Override
    public Optional<Cotizacion> findByFolio(String folio) {
        return jpaRepository.findByNumeroFolio(folio).map(mapper::toDomain);
    }

    @Override
    public Cotizacion save(Cotizacion cotizacion) {
        var entity = mapper.toEntity(cotizacion);
        return mapper.toDomain(jpaRepository.save(entity));
    }
}
```

## Convenciones de Tablas PostgreSQL

- Nombres de tabla: `snake_case` plural (`cotizaciones`, `agents`, `zip_codes`)
- Nombres de columna: `snake_case` (`numero_folio`, `created_at`)
- PKs: `UUID` generado con `gen_random_uuid()`
- FKs: columna `<entidad>_id` + `REFERENCES <tabla>(id)`
- Timestamps: `TIMESTAMPTZ` (con zona horaria), siempre UTC
- Índices: documentar el caso de uso en comentario SQL junto al `CREATE INDEX`

## Separación de Modelos (obligatorio)

| Tipo | Propósito | Anotaciones |
|------|-----------|-------------|
| `entity/` | Mapa exacto de tabla JPA | `@Entity`, `@Table`, `@Column` |
| `dto/` Request | Datos que el cliente envía | `@Valid`, `@NotNull`, `@Size` |
| `dto/` Response | Lo que la API retorna | `record` inmutable, sin datos internos |
| `dto/` Doc | Estructura de campos JSONB | POJO plano, serializable con Jackson |

## Anti-patrones Prohibidos

- Queries SQL/JPQL en services (van en repositories)
- Entidades JPA expuestas directamente como response HTTP (mapear a DTO)
- Editar migraciones Flyway ya aplicadas (crear una nueva)
- `@Transactional` en controllers (va en services)
- Queries N+1 — usar `@EntityGraph` o `JOIN FETCH` cuando se necesiten relaciones
- Credenciales de BD en código (usar variables de entorno / `application.yml`)
