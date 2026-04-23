---
name: Project Stack & Architecture
description: Stack Angular 19, estructura de capas frontend, rutas registradas, configuración HTTP
type: project
---

# Stack Frontend

- **Framework:** Angular 19 standalone components
- **Estilos:** design system en `src/styles.css` (clases globales, sin CSS por componente salvo shell)
- **HTTP:** `provideHttpClient(withInterceptors([authInterceptor]))` en `app.config.ts`
- **Auth:** `AuthService` con signals (`token`, `role`, `loading`). Post-login: EJECUTIVO_CUENTA → `/cotizador`, ADMINISTRADOR → `/admin`

## Arquitectura de capas (orden de implementación)

```
domain/        → modelos e interfaces puras
infrastructure/ → repositorios HTTP (@Injectable providedIn root)
application/   → use cases (delegan al repositorio)
ui/            → pages (smart) y components (presentacionales)
```

## Rutas registradas en app.routes.ts

| Path | Componente | Guard |
|------|-----------|-------|
| /login | LoginPage | — |
| /forbidden | ForbiddenPage | — |
| /cotizador | CotizadorPage | authGuard |
| /quotes/:folio/general-info | GeneralInfoPage | authGuard |
| /quotes/:folio/locations | UbicacionesPageComponent | authGuard + roleGuard('EJECUTIVO_CUENTA') |

## Archivos clave

- `src/app/app.config.ts` — providers globales
- `src/app/app.routes.ts` — todas las rutas
- `src/app/core/interceptors/auth.interceptor.ts` — inyecta Bearer token, maneja 401
- `src/app/core/guards/auth.guard.ts` — protege rutas autenticadas
- `src/app/shared/ui/index.ts` — barrel de componentes compartidos
