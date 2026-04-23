---
name: SPEC-007 implementacion completada
description: Estado de implementacion de SPEC-007 Catalogos de Referencia en plataforma-core-ohs. Incluye decisiones arquitectonicas y estructura creada.
type: project
---

SPEC-007 implementada en feature/SPEC-007-catalogo-referencia-core-ohs (base: sprint-01).

**Why:** Servicio plataforma-core-ohs era una carpeta vacia. Se creo el proyecto Spring Boot completo desde cero.

**How to apply:** Al hacer PR a sprint-01, revisar que los 4 dominios (agent, zipcode, firetariff, zonefactor) estan completos y los tests unitarios + WebMvcTest pasan.

## Estructura creada

- `plataforma-core-ohs/build.gradle.kts` — Gradle Kotlin DSL, Java 21, Spring Boot 3.4.1
- `plataforma-core-ohs/settings.gradle.kts`
- `src/main/resources/application.yml` — puerto 8081, flyway habilitado
- `src/main/resources/application-test.yml` — H2 in-memory para tests
- 4 migraciones Flyway: V1 agents, V2 zip_codes, V3 fire_tariffs, V4 zone_factors

## Dominio (CERO dependencias Spring/JPA)

- `domain/agent/model/Agent.java` + TipoIdentificacion.java
- `domain/zipcode/model/ZipCode.java` + CodigoPostal.java (VO con validacion 6 digitos)
- `domain/firetariff/model/FireTariff.java` (invariante: tasaBase > 0)
- `domain/zonefactor/model/ZoneFactor.java` (invariante: factorTEV > 0 y factorFHM > 0)

## Servicios de dominio

- AgentService, ZipCodeService, FireTariffService, ZoneFactorService
- Cada uno implementa sus use cases (Crear + Obtener)

## Infraestructura

- Entidades JPA: AgentEntity, ZipCodeEntity, FireTariffEntity, ZoneFactorEntity
- Repositorios JPA: AgentJpaRepository, ZipCodeJpaRepository, etc.
- Adaptadores JPA: AgentJpaAdapter, ZipCodeJpaAdapter, etc.
- Mappers: AgentMapper, ZipCodeMapper, etc.
- Controllers REST: AgentController (/v1/agents), ZipCodeController (/v1/zip-codes), FireTariffController (/v1/tariffs/fire), ZoneFactorController (/v1/zone-factors)
- JWT: JwtService, JwtAuthFilter, SecurityConfig (stateless, @EnableMethodSecurity)
- GlobalExceptionHandler: RFC 7807 para 404/409/422
- OpenApiConfig: Swagger con BearerAuth

## Tests

- AgentServiceTest: 6 escenarios (crear, duplicado, buscar, no encontrado, listar, desactivar, actualizar)
- ZipCodeServiceTest: 5 escenarios (crear valido, 5 digitos, con letras, buscar, no encontrado, paginar)
- FireTariffServiceTest: 5 escenarios
- ZoneFactorServiceTest: 5 escenarios
- AgentControllerTest: @WebMvcTest con seguridad JWT (201, 403, 401, paginacion, 409, token expirado)
- ZoneFactorControllerTest: @WebMvcTest (201, 200, lista, 401 sin token, 404, 403)
- ZipCodeControllerTest: @WebMvcTest (201, 422 codigo invalido, 200 buscar)
- FireTariffControllerTest: @WebMvcTest (201, lista, buscar por clave, actualizar)
- TestJwtHelper.java: genera tokens de test para ADMINISTRADOR y EJECUTIVO_CUENTA

## Decisiones tecnicas clave

1. JwtService se instancia como @Bean en SecurityConfig (no es @Component) para recibir ${jwt.secret} via @Value
2. JwtAuthFilter retorna 401 directamente si el token esta expirado (antes del FilterChain)
3. CodigoPostal es record con validacion en constructor — el service no necesita validar por separado
4. activo en AgentEntity es Boolean (no boolean primitivo) para compatibilidad con Lombok @Data
5. ZipCodeEntity usa codigo_postal como @Id String (no UUID)
