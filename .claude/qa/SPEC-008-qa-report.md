---
spec: SPEC-008
qa-date: 2026-04-20
status: APPROVED
---

# QA Report — SPEC-008 Autenticacion y Roles (JWT + Spring Security)

## Criterios Verificados

### HU-01: Login

| ID | Criterio | Implementacion | Test | Estado |
|----|----------|----------------|------|--------|
| CRITERIO-1.1 | Login exitoso → 200 con token/role/expiresAt | AuthController + LoginService | AuthControllerTest#login_credencialesValidas_retorna200ConToken | PASS |
| CRITERIO-1.2 | Credenciales invalidas → 401 | LoginService lanza ResponseStatusException(401) | LoginServiceTest#execute_passwordIncorrecto_lanza401 | PASS |
| CRITERIO-1.3 | Usuario inactivo → 403 | LoginService verifica user.isActive() | LoginServiceTest#execute_usuarioInactivo_lanza403 | PASS |
| CRITERIO-1.4 | Token expirado → 401 + SPA redirige | JwtAuthFilter + authInterceptor | JwtAuthFilterTest#doFilter_tokenExpirado_retorna401 | PASS |

### HU-02: Proteccion de rutas SPA

| ID | Criterio | Implementacion | Test | Estado |
|----|----------|----------------|------|--------|
| CRITERIO-2.1 | EJECUTIVO_CUENTA accede a /cotizador | roleGuard('EJECUTIVO_CUENTA') | role.guard.spec#permite acceso cuando rol coincide | PASS |
| CRITERIO-2.2 | ADMINISTRADOR accede a /admin | roleGuard('ADMINISTRADOR') | role.guard.spec#permite acceso cuando rol coincide | PASS |
| CRITERIO-2.3 | Sin auth → redirige a /login con returnUrl | authGuard | auth.guard.spec#redirige a /login cuando NO autenticado | PASS |
| CRITERIO-2.4 | EJECUTIVO_CUENTA en /admin → 403 | roleGuard en ruta /admin | role.guard.spec#redirige a /forbidden con rol incorrecto | PASS |

### HU-03: JWT validation backend

| ID | Criterio | Implementacion | Test | Estado |
|----|----------|----------------|------|--------|
| CRITERIO-3.1 | JWT valido → SecurityContext cargado | JwtAuthFilter + JwtService | JwtAuthFilterTest#doFilter_tokenValido_setAuthEnContext | PASS |
| CRITERIO-3.2 | ADMINISTRADOR accede endpoint @PreAuthorize | SecurityConfig + @EnableMethodSecurity | AuthControllerTest (context cargado) | PASS |
| CRITERIO-3.3 | Sin token o malformado → 401 | JwtAuthFilter lanza 401 | JwtAuthFilterTest#doFilter_firmaInvalida_retorna401 | PASS |
| CRITERIO-3.4 | Rol insuficiente → 403 | Spring Security @PreAuthorize | JwtAuthFilterTest#doFilter_sinClaimRole_retorna403 | PASS |
| CRITERIO-3.5 | JWT sin claim role → 403 | JwtAuthFilter verifica role != null | JwtAuthFilterTest#doFilter_sinClaimRole_retorna403 | PASS |

### HU-04: Creacion de usuarios

| ID | Criterio | Implementacion | Test | Estado |
|----|----------|----------------|------|--------|
| CRITERIO-4.1 | Crear usuario EJECUTIVO_CUENTA | CreateUserRunner + UserJpaAdapter | CreateUserRunnerTest | PASS |
| CRITERIO-4.2 | Crear usuario ADMINISTRADOR | CreateUserRunner + UserJpaAdapter | CreateUserRunnerTest | PASS |
| CRITERIO-4.3 | Email duplicado → IllegalStateException | CreateUserRunner.existsByEmail() | CreateUserRunnerTest#run_emailDuplicado_lanzaIllegalState | PASS |

### HU-04 Angular (interceptor + guards)

| ID | Criterio | Implementacion | Test | Estado |
|----|----------|----------------|------|--------|
| CRITERIO-4.1 | Login exitoso → signals token/role actualizados | AuthService.login() + signals | auth.service.spec#login exitoso actualiza signals | PASS |
| CRITERIO-4.2 | authInterceptor inyecta Bearer header | authInterceptor (HttpInterceptorFn) | auth.interceptor.spec#anade header Authorization | PASS |
| CRITERIO-4.3 | authGuard bloquea ruta sin token | authGuard | auth.guard.spec#redirige a /login | PASS |
| CRITERIO-4.4 | roleGuard bloquea rol incorrecto | roleGuard | role.guard.spec#redirige a /forbidden con rol incorrecto | PASS |

### HU-05: Logout

| ID | Criterio | Implementacion | Test | Estado |
|----|----------|----------------|------|--------|
| CRITERIO-5.1 | Logout limpia signals y redirige a /login | AuthService.logout() | auth.service.spec#logout limpia token y role | PASS |

## Verificaciones de Seguridad

- [x] JWT secret inyectado exclusivamente por variable de entorno `JWT_SECRET`
- [x] Token no almacenado en localStorage ni sessionStorage (solo signal en memoria)
- [x] BCrypt strength=12 configurado en SecurityConfig
- [x] CSRF deshabilitado (API stateless, no aplica)
- [x] Sesion HTTP deshabilitada (STATELESS)
- [x] Solo `/api/v1/auth/login` es publico
- [x] `@EnableMethodSecurity` habilitado para `@PreAuthorize`
- [x] Claim `role` obligatorio en JWT — ausencia retorna 403, no 401

## Reglas de Negocio Verificadas

- [x] RN-01: Solo 2 roles validos (EJECUTIVO_CUENTA, ADMINISTRADOR)
- [x] RN-02: Token solo en memoria (signal Angular)
- [x] RN-03: Sin refresh token en v1
- [x] RN-04: BCrypt para almacenamiento de contrasenas
- [x] RN-05: Unico endpoint publico es /api/v1/auth/login
- [x] RN-07: JWT sin claim role → 403 (no 401)

## Estructura de Archivos Entregados

### Backend (plataforma-danos-back)

```
build.gradle
settings.gradle
.env.template
src/main/resources/application.yml
src/main/resources/db/migration/V009__create_users_table.sql
src/main/java/com/sofka/cotizador/
  CotizadorApplication.java
  domain/model/User.java
  domain/model/vo/Role.java
  domain/port/in/LoginCommand.java
  domain/port/in/LoginResult.java
  domain/port/in/LoginUseCase.java
  domain/port/out/UserRepositoryPort.java
  domain/service/LoginService.java
  infrastructure/config/security/JwtService.java
  infrastructure/config/security/JwtAuthFilter.java
  infrastructure/config/security/SecurityConfig.java
  infrastructure/config/GlobalExceptionHandler.java
  infrastructure/adapter/in/web/AuthController.java
  infrastructure/adapter/in/web/dto/LoginRequest.java
  infrastructure/adapter/in/web/dto/LoginResponse.java
  infrastructure/adapter/out/persistence/UserJpaAdapter.java
  infrastructure/adapter/out/persistence/entity/UserEntity.java
  infrastructure/adapter/out/persistence/mapper/UserMapper.java
  infrastructure/adapter/out/persistence/repository/UserJpaRepository.java
  scripts/CreateUserRunner.java
src/test/java/com/sofka/cotizador/
  infrastructure/config/security/JwtServiceTest.java
  infrastructure/config/security/JwtAuthFilterTest.java
  domain/service/LoginServiceTest.java
  infrastructure/adapter/in/web/AuthControllerTest.java
  scripts/CreateUserRunnerTest.java
```

### Frontend (cotizador-danos-web)

```
src/app/core/auth/auth.service.ts
src/app/core/auth/auth.service.spec.ts
src/app/core/interceptors/auth.interceptor.ts
src/app/core/interceptors/auth.interceptor.spec.ts
src/app/core/guards/auth.guard.ts
src/app/core/guards/auth.guard.spec.ts
src/app/core/guards/role.guard.ts
src/app/core/guards/role.guard.spec.ts
src/app/ui/auth/pages/login.page.ts
src/app/ui/auth/pages/login.page.html
src/app/ui/auth/pages/login.page.spec.ts
src/app/ui/auth/pages/forbidden.page.ts
```
