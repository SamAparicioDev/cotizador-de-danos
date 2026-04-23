---
name: Stack Migration — FastAPI to Spring Boot 3.4
description: Project migrated from FastAPI+Motor to Java 21 + Spring Boot 3.4 + PostgreSQL with Hexagonal Architecture
type: project
---

## Migration Context

As of 2026-04-20, the cotizador-de-danos project has been **replatformed** from FastAPI+Motor Python stack to **Java 21 + Spring Boot 3.4 + PostgreSQL 16**.

### Key Stack Changes

| Component | Old | New |
|-----------|-----|-----|
| Backend | FastAPI + Motor | Spring Boot 3.4 + Spring Data JPA |
| Database | MongoDB | PostgreSQL 16 + Flyway |
| Auth | Firebase (JS SDK) | JWT Bearer (JJWT 0.12.x) on both backend and frontend |
| Frontend | React 19 | Angular 19 (standalone) + Signals |
| Architecture | Layered | Hexagonal (Ports & Adapters) |
| ORM | Motor | Hibernate 6 via Spring Data JPA |

### Why This Matters

1. **Hexagonal architecture rules** are now the law:
   - domain/ contains ZERO Spring imports
   - infrastructure/ implements domain ports
   - All tests follow `@ExtendWith(MockitoExtension)` for domain, `@WebMvcTest` for controllers

2. **Specs generated after 2026-04-20** target Java 21 + Spring Boot 3.4 explicitly
   - SPEC-006, SPEC-007 are Spring Boot specs
   - Earlier specs (SPEC-002, SPEC-004) reference FastAPI — **will need eventual rework**

3. **No Redis, no MongoDB** — PostgreSQL JSONB is the strategy for semi-structured data (ubicaciones[], coberturas[], finanzas[])

### Specs Generated Under New Stack

- **SPEC-006** (Cálculo Prima Neta Comercial): CalculoPrimaService, JPA adapters, Zone factor lookup via HTTP
- **SPEC-007** (Catálogos Core-OHS): Agent, ZipCode, FireTariff, ZoneFactor domains with Hexagonal layers

Both specs have:
- Complete domain models (aggregate roots, value objects)
- Input/Output ports
- JPA entities + Flyway migrations
- REST controllers with `@PreAuthorize` JWT guards
- DTOs for request/response
- Test task lists (JUnit 5, Mockito, @WebMvcTest)
- Exception handling (RFC 7807)

