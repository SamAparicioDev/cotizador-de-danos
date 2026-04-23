# Specs — Cotizador de Daños

Especificaciones técnicas ASDD del proyecto. Fuente de verdad para todos los agentes de desarrollo.

## Ciclo de Vida

```
DRAFT → APPROVED → IN_PROGRESS → IMPLEMENTED → DEPRECATED
```

> **Regla de Oro:** Sin `status: APPROVED` → ningún agente implementa código.

## Índice de Specs

| ID | Archivo | Épica | Micros | Estado |
|----|---------|-------|--------|--------|
| SPEC-001 | `SPEC-001-conversiones.spec.md` | Módulo de Conversiones (Dashboard KPI) | cotizador-danos-web + plataforma-danos-back | DRAFT |
| SPEC-002 | `SPEC-002-gestion-folio-cotizacion.spec.md` | Crear y recuperar folio de cotización (`/cotizador`) | core-ohs + back + web | DRAFT |
| SPEC-003 | `SPEC-003-datos-generales-asegurado.spec.md` | Captura de asegurado, agente y vigencia (`/general-info`) | back + web (core-ohs catálogo agentes) | DRAFT |
| SPEC-004 | `SPEC-004-gestion-ubicaciones-layout.spec.md` | CRUD de ubicaciones con validación de CP y zona (`/locations`) | core-ohs + back + web | DRAFT |
| SPEC-005 | `SPEC-005-coberturas-y-garantias.spec.md` | Selección de coberturas, tarifas y garantías (`/technical-info`) | core-ohs + back + web | DRAFT |
| SPEC-006 | `SPEC-006-calculo-prima-neta-comercial.spec.md` | Motor de cálculo actuarial y resumen financiero (`/terms-and-conditions`) | core-ohs + back + web | DRAFT |
| SPEC-007 | `SPEC-007-catalogo-referencia-core-ohs.spec.md` | Administración de catálogos maestros en plataforma-core-ohs | core-ohs | DRAFT |

## Flujo del Cotizador de Daños

```
/cotizador                          → SPEC-002 (Gestión de Folio)
  └── /quotes/{folio}/general-info  → SPEC-003 (Datos Generales)
  └── /quotes/{folio}/locations     → SPEC-004 (Ubicaciones)
  └── /quotes/{folio}/technical-info→ SPEC-005 (Coberturas y Garantías)
  └── /quotes/{folio}/terms-and-conditions → SPEC-006 (Cálculo de Prima)

plataforma-core-ohs (base de datos de referencia)
  └── Catálogos: agentes, CPs, tarifas, factores → SPEC-007
```

## Dependencias entre Specs

```
SPEC-007 (catálogos core-ohs)
  ← SPEC-002 (folios)
  ← SPEC-003 (agentes)
  ← SPEC-004 (zip codes / nivel_zona)
  ← SPEC-005 (tarifas incendio)
  ← SPEC-006 (factores zona catastrófica)
```

## Cómo aprobar una spec

1. Abrir el archivo `.spec.md` correspondiente.
2. Cambiar en el frontmatter: `status: DRAFT` → `status: APPROVED`.
3. Actualizar `updated: YYYY-MM-DD`.
4. Invocar implementación: `/implement-backend` o `/implement-frontend`.
