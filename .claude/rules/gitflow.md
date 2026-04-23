---
description: Convenciones de GitFlow, ciclo TDD y commits atómicos. Aplica a todos los agentes que escriben o modifican código.
paths:
  - "**/*.java"
  - "**/*.ts"
  - "**/*.spec.ts"
  - "**/*Test.java"
---

# GitFlow + TDD + Atomic Commits

## GitFlow — Estructura de Ramas

```
main          ← producción, solo merge desde release/* o hotfix/*
develop       ← integración general entre sprints
sprint-XX     ← rama de sprint activo (base de features del sprint)
feature/*     ← un feature por SPEC, se crea desde sprint-XX
release/*     ← preparación de release (bump version, QA final)
hotfix/*      ← fixes urgentes sobre main
```

**Rama activa actualmente: `sprint-01`**
Features del sprint se crean desde `sprint-01` y hacen PR a `sprint-01`.

### Naming de ramas

```
feature/SPEC-001-conversiones
feature/SPEC-002-gestion-folio
feature/SPEC-008-autenticacion-jwt
hotfix/SPEC-003-nit-validation
```

### Reglas de merge

- `feature/*` → **Pull Request** a `sprint-XX` (rama del sprint activo). Nunca merge directo.
- PR requiere: todos los tests en GREEN, cobertura ≥ 80%, QA aprobado.
- Al cerrar sprint: `sprint-XX` → `develop` → `main` vía `release/*`.
- **Force push prohibido** en `sprint-*`, `develop` y `main`.

### Al iniciar un feature (orquestador lo hace)

```bash
# Desde la rama del sprint activo
git checkout sprint-01
git pull origin sprint-01
git checkout -b feature/SPEC-XXX-nombre-feature
```

---

## TDD — Ciclo Obligatorio RED → GREEN → REFACTOR

Cada unidad funcional (método, endpoint, componente) sigue este ciclo antes de pasar a la siguiente.

```
┌─────────────┐     ┌─────────────┐     ┌──────────────┐
│  RED        │────▶│  GREEN      │────▶│  REFACTOR    │
│  Escribir   │     │  Implementar│     │  Limpiar sin │
│  test que   │     │  lo mínimo  │     │  romper tests│
│  falla      │     │  para pasar │     │              │
└─────────────┘     └─────────────┘     └──────────────┘
      │                    │                    │
      ▼                    ▼                    ▼
  commit RED           commit GREEN        commit REFACTOR
  (si es test          (implementación)    (solo si hay
  no trivial)                              cambio real)
```

### Quién hace qué

| Fase | Agente | Acción |
|------|--------|--------|
| RED | `test-engineer-backend` / `test-engineer-frontend` | Escribe test que falla. Verifica que falla por la razón correcta. |
| GREEN | `backend-developer` / `frontend-developer` | Implementa el mínimo para que el test pase. No más. |
| REFACTOR | `backend-developer` / `frontend-developer` | Limpia: extrae método, renombra, elimina duplicación. Tests deben seguir en verde. |

### Granularidad del ciclo

- **Un ciclo por caso de aceptación Gherkin** de la spec.
- No mezclar múltiples criterios en un solo GREEN.
- REFACTOR es opcional — solo si hay deuda real.

---

## Commits Atómicos — Convención

Cada commit contiene **un solo cambio lógico** (un test, una implementación, un refactor). Si el diff toca más de una capa sin relación, dividir en commits separados.

### Prefijos TDD en el subject

```
test(scope): RED - <descripción del test>
feat(scope): GREEN - <descripción de la implementación>
refactor(scope): <descripción del refactor>
```

### Ejemplos

```
test(auth): RED - login con credenciales inválidas retorna 401
feat(auth): GREEN - LoginService valida password con BCrypt
refactor(auth): extraer CredentialValidator de LoginService

test(folio): RED - generar folio con secuencia correcta
feat(folio): GREEN - FolioService genera número con padding de 5 dígitos

test(cotizacion-dash): RED - tabla muestra prima en formato COP
feat(cotizacion-dash): GREEN - OhsCurrencyPipe formatea con separador de miles
```

### Formato completo (Conventional Commits)

```
<type>(<scope>): <imperative summary ≤72 chars>

[body — solo si el WHY no es obvio]
[breaking change / issue ref]
```

Types: `feat`, `fix`, `refactor`, `test`, `chore`, `docs`, `build`, `ci`, `perf`

**Nunca en el subject:**
- "This commit...", "I", "now", "currently"
- "Generated with Claude Code" o atribución de IA
- Emoji (salvo que el proyecto lo defina)
- Reestatar el nombre del archivo

---

## Flujo Completo por Feature

```
1. Orquestador crea rama feature/SPEC-XXX
2. Por cada criterio de aceptación en la spec:
   a. test-engineer escribe test (RED) → commit
   b. developer implementa (GREEN) → commit
   c. developer refactoriza si aplica → commit
3. Tests corren en CI: todos GREEN
4. QA valida criterios Gherkin
5. PR a develop
```

---

## Comandos de Referencia

```bash
# Verificar estado antes de commitear
git status
git diff --staged

# Commit atómico
git add <archivo-específico>
git commit -m "test(auth): RED - token expirado retorna 401"

# Nunca
git add .   # (salvo que TODOS los cambios sean del mismo ciclo)
git commit --amend  # prohibido en commits ya pusheados
```
