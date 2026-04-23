---
name: Project Architecture and Build Environment
description: Key architecture decisions, build quirks, and pre-existing test issues in plataforma-danos-back
type: project
---

## Build Environment

- No `gradlew` wrapper in `plataforma-danos-back/`. Use system Gradle at `~/.gradle/wrapper/dists/gradle-8.9-bin/.../gradle-8.9/bin/gradle`.
- The `build/` directory is often owned by root (from Docker/CI runs), causing `clean` task to fail with permission errors. Use `-Dorg.gradle.project.buildDir=/tmp/danos-build` to avoid.
- After tasks run, Gradle tries to write to `executionHistory.bin` which is also root-owned and fails. The actual task (compileJava, test) reports SUCCESS before the cache write failure — don't confuse `BUILD FAILED` from cache write with compilation/test failures.
- Command pattern: `gradle --project-dir plataforma-danos-back -Dorg.gradle.project.buildDir=/tmp/danos-build --no-daemon <task>`

**Why:** Build directory permission issues arise from CI/Docker runs as root.
**How to apply:** Always use alternate buildDir and --no-daemon when running gradle tasks.

## Pre-existing Test Failures (before SPEC-004)

The following test failures existed before SPEC-004 and are NOT caused by our changes:
- `AuthControllerTest.login_bodyVacio_retorna422` — expects 422, gets 400. Spring validation behavior mismatch.
- `CotizacionControllerTest` — context failed to load because `CrearCotizacionUseCase` and `CotizacionRepositoryPort` were missing `@MockitoBean`. Fixed in SPEC-004 by adding those mocks. Also `jjwt-impl` was `runtimeOnly` but needed at compile time for `DefaultClaims` — fixed by adding `testImplementation` in `build.gradle`.
- `CotizacionControllerTest.datosGenerales_sinToken_retorna401` — expects 401 but Spring Security returns 403 for unauthenticated access to this endpoint.

## Cotizacion Aggregate — Constructor Signature (after SPEC-004)

Two constructors exist:
1. Original (backward compat): `(UUID id, String numeroFolio, String estadoCotizacion, Integer version, String usuarioModifico, DatosAsegurado datosAsegurado, UUID agenteId, LocalDate vigenciaInicio, LocalDate vigenciaFin, Instant createdAt, Instant updatedAt)`
2. New with ubicaciones: same as above + `List<Ubicacion> ubicaciones` as last parameter

## CotizacionMapper Pattern

`CotizacionMapper` (in `infrastructure/adapter/out/persistence/mapper/`) is a plain Java class (no Spring annotations), instantiated as `@Bean` in `DomainConfig`. Maps between `Cotizacion` domain and `CotizacionEntity` JPA. Now also maps `List<UbicacionDoc>` ↔ `List<Ubicacion>`.

## Domain Service Wiring

Domain services have no Spring annotations. They are wired in `infrastructure/config/DomainConfig.java` as `@Bean` methods with constructor injection from ports (interfaces). Follow this pattern when adding new services.

## JSONB Persistence Pattern

Sub-collections (ubicaciones, coberturas) stored as JSONB in PostgreSQL. Pattern:
- Entity: `@JdbcTypeCode(SqlTypes.JSON) @Column(name="ubicaciones", columnDefinition="jsonb") @Builder.Default private List<UbicacionDoc> ubicaciones = new ArrayList<>();`
- Doc class: plain POJO in `entity/` package with public fields
- Flyway migration: `ALTER TABLE cotizaciones ADD COLUMN IF NOT EXISTS ubicaciones JSONB NOT NULL DEFAULT '[]';`

## Cotizacion Aggregate — Constructor Signature (after SPEC-005)

Three constructors exist:
1. `(11 params)` — delegates to 13-param constructor with null, null for ubicaciones and coberturas
2. `(12 params with ubicaciones)` — delegates to 13-param constructor with null for coberturas
3. `(13 params full)` — canonical: all fields including `List<CoberturaPorUbicacion> coberturasPorlubicacion`

## HTTP Adapters Pattern (SPEC-005)

HTTP adapters instantiated manually via DomainConfig @Bean methods. `baseUrl` is passed as constructor parameter (injected via `@Value` in the `@Bean` method). Do NOT use `@Value` directly in adapter fields when the adapter is not a Spring @Component.

## CotizacionRepositoryPort — method name

The port method is `save(Cotizacion)` — not `guardar`. Always use `save` in domain services.

## Pre-existing Test Failures (after SPEC-005)

Three pre-existing test failures remain:
- `AuthControllerTest.login_bodyVacio_retorna422` — Spring returns 400 not 422
- `CotizacionControllerTest.datosGenerales_sinToken_retorna401` — Spring Security returns 403 for unauthenticated
- `CotizacionControllerTest.datosGenerales_bodySinCampos_retorna422` — Spring returns 400 not 422

When adding new dependencies to CotizacionController, always add corresponding `@MockitoBean` entries to `CotizacionControllerTest` to keep WebMvcTest context loadable.
