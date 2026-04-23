---
name: ASDD Domain Terminology
description: Canonical terminology for the damage quotation system (Cotizador de Daños)
type: reference
---

## Core Entities

| Term | Field Name | Type | Description | Example |
|------|-----------|------|-------------|---------|
| Folio | `numero_folio` | string | Official, unique, sequentially generated quota ID | "COT-000123" |
| Quotation | `cotizacion` | Aggregate | Root aggregate holding all quota data | Document in MongoDB |
| Location | `ubicacion` | Sub-aggregate | Insurable location within a quotation | Array items in `ubicaciones[]` |
| ZIP Code | `codigo_postal` | string | Mexican postal code (5 digits) | "06500" |
| Technical Zone | `nivel_zona` | string | Geographic risk level | "CAT" or "FHM" |
| Location Description | `descripcion_ubicacion` | string | User-given name/description of location | "Local in Av. Paseo" |
| Configuration Layout | `configuracion_layout` | section | Container of locations within quotation | See SPEC-004 |
| Complete Location | `ubicacion_completa` | derived | Location with all required fields filled + validated CP | State = "COMPLETA" |

## Quotation States

| State | Spanish | Field | Description |
|-------|---------|-------|-------------|
| DRAFT | BORRADOR | `estado_cotizacion` | Initial state, data being entered |
| IN PROCESS | EN_PROCESO | `estado_cotizacion` | Core data entered, validations passed |
| CALCULATED | CALCULADA | `estado_cotizacion` | Premium calculated, ready for export |

## User Roles

| Role | Spanish | Permissions |
|------|---------|-----------|
| Account Executive | Ejecutivo de Cuenta | Create quotation, manage locations, enter data, calculate |
| (Future) Admin | Administrador | System-wide management |

## Audit Fields

| Field | Type | Description |
|-------|------|-------------|
| `version` | integer | Optimistic locking counter; incremented per mutation |
| `usuario_modifico` | string (Firebase UID) | Last user who modified the aggregate |
| `fecha_creacion` | datetime UTC | Creation timestamp |
| `fecha_ultima_actualizacion` | datetime UTC | Last modification timestamp |

## Integration Points

| Service | Endpoint | Purpose |
|---------|----------|---------|
| plataforma-core-ohs | POST /v1/folios | Generate official folio number (SPEC-002) |
| plataforma-core-ohs | GET /v1/zip-codes/{zipCode} | Validate CP and fetch technical zone (SPEC-004) |
| plataforma-danos-back | /api/v1/cotizaciones/* | CRUD quotations and locations |
| cotizador-danos-web | `/quotes/{folio}/*` | SPA quotation workflow |

## Special Rules

1. **Minimum Locations for Calculation**: At least 1 `ubicacion_completa` required to enable "Calculate"
2. **Cannot Delete Last Location**: Only if `estado_cotizacion` is `BORRADOR`; blocked for EN_PROCESO/CALCULADA
3. **Incomplete Locations**: Show alerts but do NOT block other operations
4. **Idempotency**: POST `/api/v1/cotizaciones` uses `Idempotency-Key` header
5. **Optimistic Locking**: PUT/DELETE require `version` match; return 409 if mismatch
