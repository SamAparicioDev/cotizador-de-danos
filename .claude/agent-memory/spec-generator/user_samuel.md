---
name: Samuel (Spec Generator Role)
description: Senior software architect generating ASDD specs for damage quotation system
type: user
---

## Role & Context

- **Email**: samaparicioden@gmail.com
- **Role**: Senior Software Architect (ASDD team)
- **Responsibility**: Generate technical specifications (`.github/specs/*.spec.md`) following ASDD workflow
- **Project**: "Cotizador de Daños" — Mexican insurance damage quotation system

## Preferences & Patterns

- Prefers **exact adherence** to template structure and frontmatter format
- Values **clear, actionable checklists** in "Lista de Tareas" section (backend, frontend, QA all spelled out)
- Wants **Gherkin criteria** (Dado/Cuando/Entonces) for each HU, including happy path, error path, edge case
- Uses **Pydantic v2** models with Field validators as spec design artifacts
- Expects **HTTP codes + detail messages** for all API error scenarios
- Demands **optimistic locking validation** (version field) for concurrent updates
- Requires **explicit list of related specs** in frontmatter (e.g., [SPEC-002, SPEC-004])

## Generated Artifacts

- SPEC-001: conversiones.spec.md
- SPEC-002: gestion-folio-cotizacion.spec.md
- SPEC-003: datos-generales-asegurado.spec.md ← latest (2026-04-19)

## Known Workflows

1. Reads `.claude/rules/backend.md`, `.claude/rules/testing.md`, spec template, and any `.github/requirements/` files in parallel
2. Explores code for existing models/routes (avoids duplication)
3. If ambiguous: lists questions before generating spec
4. Generates spec using template EXACTLY
5. Saves in `.github/specs/<feature-kebab-case>.spec.md`
6. Status always `DRAFT` initially — user approves before implementation starts
