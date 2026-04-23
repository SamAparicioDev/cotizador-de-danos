---
name: Arquitectura de Cotizador de Daños — Stack y Convenciones
description: Stack obligatorio, convenciones de código y arquitectura por capa del proyecto Cotizador de Daños
type: project
---

## Stack Obligatorio

**Backend (todos los servicios):**
- Python 3.12 + FastAPI (async REST)
- Motor (`motor.motor_asyncio`) — único cliente async permitido para MongoDB
- Pydantic v2 para schemas y validación
- Firebase Admin SDK para autenticación
- Uvicorn como servidor ASGI

**Base de datos:**
- MongoDB 5.0+ (sin ninguna DB relacional)
- Colecciones en snake_case plural (`agents`, `zip_codes`, `fire_tariffs`, `zone_factors`)
- No usar `_id` de MongoDB en respuestas API — mapear a `uid` u otro campo explícito

**API:**
- Versionada con `/v1/` como prefijo base
- Arquitectura en 4 capas: routes → services → repositories → MongoDB
- Formato de error consistente: `{ "detail": "<mensaje>" }`

## Convenciones de Código

- **snake_case** para módulos, funciones, variables y nombres de colecciones
- **Timestamps UTC** con `datetime.utcnow()` — nunca fechas locales
- **async/await obligatorio** en cualquier función que acceda a BD
- **Inyección de dependencias** con `Depends(get_db)` únicamente en routers
- RFC de Firebase como UID único en MongoDB (no MongoDB `_id`)

## Nombrado de Archivos y Directorios

| Artefacto | Convención | Ejemplo |
|-----------|-----------|---------|
| Router | `<feature>_router.py` | `agent_router.py` |
| Service | `<feature>_service.py` | `agent_service.py` |
| Repository | `<feature>_repository.py` | `agent_repository.py` |
| Model | `<feature>_model.py` | `agent_model.py` |
| Test | `test_<feature>_<layer>.py` | `test_agent_service.py` |

Máximo 4 archivos nuevos por feature (router + service + repo + model).

## Distribución de Responsabilidades

| Capa | Qué va | Qué NO va |
|------|--------|-----------|
| **routes/** | Parsear HTTP, Depends(), delegar | Lógica de negocio, queries MongoDB |
| **services/** | Reglas de negocio, validaciones | Queries directas, imports FastAPI |
| **repositories/** | Queries MongoDB (CRUD) via Motor | Lógica de negocio |
| **models/** | Schemas Pydantic, validación estructural | Lógica de negocio, acceso a BD |

## Testing

Framework: pytest + pytest-asyncio

**Pirámide recomendada:**
- 70% unitarios (lógica aislada con mocks)
- 20% integración (flujos entre capas)
- 10% E2E (críticos)

**Estructura AAA obligatoria:**
```
# GIVEN — preparar contexto
# WHEN  — ejecutar acción
# THEN  — verificar resultado
```

Meta de cobertura: >= 80% en lógica de negocio (quality gate en CI).

## Organización de Specs

- Ubicación: `.claude/specs/SPEC-###-<nombre-kebab-case>.spec.md`
- Frontmatter obligatorio: id, status (DRAFT → APPROVED → IN_PROGRESS → IMPLEMENTED), feature, created, updated, author, version, related-specs
- Relacionadas son refs a otras specs en el mismo proyecto (ej. [SPEC-002, SPEC-003])
