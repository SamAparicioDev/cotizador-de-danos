---
name: Generated Specs Index
description: Tracking of all specs generated in this project with their IDs, features, and dependencies
type: project
---

## Generated Specs

### SPEC-004: Gestión de Ubicaciones en el Layout de Cotización
- **Feature**: gestion-ubicaciones-layout
- **Created**: 2026-04-19
- **Status**: DRAFT
- **File**: `.github/specs/gestion-ubicaciones-layout.spec.md`
- **Related**: [SPEC-002, SPEC-003, SPEC-005]
- **Key Patterns**:
  - Sub-agregado incrustado (`ubicaciones[]` dentro de `cotizacion`)
  - Validación en cascada (cliente → backend → core-ohs)
  - Optimistic locking con `version`
  - Restricción de eliminación condicional por estado
  - Alertas no bloqueantes
  - 5 Historias de Usuario, 14 criterios Gherkin
  - HTTP endpoints: POST, GET, PUT, DELETE con path params
  - 5 componentes React nuevos + 2 hooks + 2 services

### SPEC-002: Gestión de Folio de Cotización
- **Feature**: gestion-folio-cotizacion
- **Created**: 2026-04-19
- **Status**: DRAFT
- **File**: `.github/specs/gestion-folio-cotizacion.spec.md`
- **Related**: [SPEC-003, SPEC-004, SPEC-005, SPEC-006]
- **Key Patterns**:
  - Idempotency con `idempotency-key` header
  - Generación secuencial atómica en core-ohs
  - Agregado raíz con `version` y `usuario_modifico`
  - Búsqueda y paginación
  - Estados: BORRADOR → EN_PROCESO → CALCULADA
  - 3 Historias de Usuario

## Naming Conventions
- File name: kebab-case (gestion-ubicaciones-layout)
- Feature ID: SPEC-### 
- MongoDB: collections en snake_case plural, documents con fields snake_case
- API: /api/v1/... versionado
- Frontend: React 19 + Vite + CSS Modules, services + hooks + pages + components
