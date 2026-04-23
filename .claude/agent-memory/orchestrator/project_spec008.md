---
name: SPEC-008 autenticacion y roles implementada
description: Estado completo de la implementacion de JWT + Spring Security en plataforma-danos-back y cotizador-danos-web
type: project
---

SPEC-008 implementada en rama feature/SPEC-008-autenticacion-roles.

**Why:** Bloquear el acceso a todos los endpoints del sistema hasta tener autenticacion JWT funcional. Prerequisito para SPEC-002, SPEC-003, SPEC-007.

**How to apply:** Al implementar cualquier endpoint futuro en plataforma-danos-back, verificar que el SecurityConfig lo tiene cubierto (anyRequest().authenticated()). El unico endpoint publico es POST /api/v1/auth/login.

Artefactos clave backend:
- JwtService en infrastructure/config/security/JwtService.java (HMAC-SHA256, secret via JWT_SECRET env)
- JwtAuthFilter en infrastructure/config/security/JwtAuthFilter.java (OncePerRequestFilter)
- SecurityConfig: stateless, CSRF off, /api/v1/auth/login publico
- LoginService en domain/service/LoginService.java (BCrypt strength=12)
- Migracion: V009__create_users_table.sql (tabla users con UUID, role check constraint)
- Script administrativo: scripts/CreateUserRunner.java

Artefactos clave frontend:
- AuthService: signals token/role/loading en core/auth/auth.service.ts
- authInterceptor: HttpInterceptorFn en core/interceptors/auth.interceptor.ts
- authGuard + roleGuard: funciones en core/guards/ (no clases)
- LoginPage en ui/auth/pages/login.page.ts con data-testid para testing
- ForbiddenPage en ui/auth/pages/forbidden.page.ts

Tests backend (15 tests):
- JwtServiceTest (4 tests): generate, validate, expired, firma invalida
- JwtAuthFilterTest (5 tests): sin header, token valido, expirado, sin role, firma invalida
- LoginServiceTest (4 tests): happy path, password incorrecto, email no registrado, inactivo
- AuthControllerTest (4 tests): @WebMvcTest — 200, 401, 403, 422
- CreateUserRunnerTest (2 tests): rol invalido, email duplicado

Tests frontend (12 tests):
- auth.service.spec.ts (4 tests): login ejecutivo, login admin, loading, logout
- auth.guard.spec.ts (2 tests): autenticado, no autenticado
- role.guard.spec.ts (3 tests): rol correcto, rol incorrecto, null
- auth.interceptor.spec.ts (3 tests): Bearer header, sin token, 401 → logout
- login.page.spec.ts (5 tests): render, submit valido, submit invalido, error 401, error 403

Reglas criticas de negocio implementadas:
- Token SOLO en memoria (signal Angular), nunca localStorage
- BCrypt strength=12 (no modificar — afecta hashes en BD)
- JWT sin claim role → 403 (no 401) — diferencia semantica importante
- SECRET minimo 256 bits (32 bytes en Base64)
