---
description: Reglas de frontend para este proyecto (Angular 19 + TypeScript + Clean Architecture). Se aplica automáticamente a archivos frontend.
paths:
  - "frontend/**"
  - "client/**"
  - "web/**"
  - "src/app/**"
---

# Reglas de Frontend — Angular 19 + Clean Architecture

## Stack aprobado

- **Angular 19** (latest stable) + **TypeScript 5.x**
- **Standalone Components** — sin `NgModule` en features nuevos
- **Angular Router** — rutas con guards funcionales
- **Angular HttpClient** — con interceptores funcionales
- **RxJS** — streams, estado asíncrono
- **Angular Signals** — estado local reactivo (`signal`, `computed`, `effect`)
- **Firebase JS SDK v10+** — autenticación cliente

**Prohibido:** React, Vue, NgModule en features nuevos, jQuery, fetch directo en componentes, Redux, NgRx (sin justificación arquitectónica), Tailwind, Bootstrap.

## Arquitectura Clean (Hexagonal adaptada a Angular)

La capa `domain` no depende de Angular. Las dependencias fluyen hacia adentro:

```
src/app/
├── domain/                        ← TypeScript puro, CERO dependencias de Angular
│   └── <feature>/
│       ├── model/                 ← interfaces, types, value objects TS
│       │   └── cotizacion.model.ts
│       └── port/                  ← interfaces de repositorios/casos de uso
│           └── cotizacion.repository.port.ts
├── application/                   ← orquestación, casos de uso
│   └── <feature>/
│       └── crear-cotizacion.usecase.ts
├── infrastructure/                ← adaptadores concretos (Angular sí importa aquí)
│   └── <feature>/
│       ├── http/                  ← implements domain port via HttpClient
│       │   └── cotizacion-http.repository.ts
│       └── firebase/              ← AuthService, token management
│           └── firebase-auth.adapter.ts
├── ui/                            ← componentes Angular (driving adapters)
│   └── <feature>/
│       ├── pages/                 ← smart components: inyectan use cases
│       │   └── cotizador.page.ts
│       └── components/            ← dumb components: solo @Input/@Output
│           └── cotizacion-card.component.ts
└── core/                          ← config singleton: interceptors, guards, providers
    ├── interceptors/
    │   └── auth.interceptor.ts
    ├── guards/
    │   ├── auth.guard.ts
    │   └── role.guard.ts
    └── config/
        └── app.config.ts
```

### Regla de dependencias (obligatoria)

```
ui → application → domain         ✅ permitido
infrastructure → domain            ✅ permitido (implements port)
domain → Angular / infrastructure  ❌ PROHIBIDO
ui → infrastructure directamente   ❌ PROHIBIDO (pasar por application)
```

## Patrones de Diseño del Proyecto (Frontend)

### Repository Port (output port del dominio)
```typescript
// domain/cotizacion/port/cotizacion.repository.port.ts
export interface CotizacionRepositoryPort {
  crear(command: CrearCotizacionCommand): Observable<CotizacionModel>;
  obtener(folio: string): Observable<CotizacionModel>;
}
```

### HTTP Adapter (implementa el port)
```typescript
// infrastructure/cotizacion/http/cotizacion-http.repository.ts
@Injectable({ providedIn: 'root' })
export class CotizacionHttpRepository implements CotizacionRepositoryPort {
  private http = inject(HttpClient);
  crear(command: CrearCotizacionCommand): Observable<CotizacionModel> {
    return this.http.post<CotizacionModel>(`${environment.apiUrl}/api/v1/cotizaciones`, command);
  }
}
```

### Use Case (application layer)
```typescript
// application/cotizacion/crear-cotizacion.usecase.ts
@Injectable({ providedIn: 'root' })
export class CrearCotizacionUseCase {
  private repo = inject(CotizacionHttpRepository);
  execute(command: CrearCotizacionCommand): Observable<CotizacionModel> {
    return this.repo.crear(command);
  }
}
```

### Smart / Dumb Component split
- **Smart (page)**: inyecta use cases, gestiona estado con signals, delega render
- **Dumb (component)**: recibe `@Input()`, emite `@Output()`, cero lógica de negocio

### Guard funcional (protección de rutas)
```typescript
// core/guards/auth.guard.ts
export const authGuard: CanActivateFn = () => {
  const auth = inject(FirebaseAuthAdapter);
  const router = inject(Router);
  return auth.isAuthenticated() ? true : router.createUrlTree(['/login']);
};

export const roleGuard = (requiredRole: string): CanActivateFn => () => {
  const auth = inject(FirebaseAuthAdapter);
  const router = inject(Router);
  return auth.role() === requiredRole ? true : router.createUrlTree(['/forbidden']);
};
```

## Interceptor Auth + RFC 7807 (obligatorio)

```typescript
// core/interceptors/auth.interceptor.ts
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(FirebaseAuthAdapter);
  const router = inject(Router);

  const token = auth.token();
  const authReq = token
    ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : req;

  return next(authReq).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status === 401) router.navigate(['/login']);
      return throwError(() => error.error); // expone objeto RFC 7807
    })
  );
};
```

## Convenciones de Código

- **`kebab-case`** para nombres de archivo: `cotizacion-card.component.ts`
- **`PascalCase`** para clases: `CotizacionCardComponent`
- **`camelCase`** para métodos y variables
- **`inject()`** en lugar de constructor injection en componentes simples
- **`takeUntilDestroyed()`** en suscripciones de componentes — nunca `unsubscribe` manual
- **`async pipe`** en templates cuando sea posible — evita suscripciones manuales

## Nomenclatura de Archivos

| Artefacto | Convención | Capa |
|-----------|-----------|------|
| Model / Interface | `<feature>.model.ts` | `domain/<feature>/model/` |
| Port interface | `<feature>.repository.port.ts` | `domain/<feature>/port/` |
| Use case | `<accion>-<feature>.usecase.ts` | `application/<feature>/` |
| HTTP repository | `<feature>-http.repository.ts` | `infrastructure/<feature>/http/` |
| Page (smart) | `<feature>.page.ts` + `.html` + `.css` | `ui/<feature>/pages/` |
| Component (dumb) | `<feature>-<rol>.component.ts` + `.html` + `.css` | `ui/<feature>/components/` |
| Guard | `<name>.guard.ts` | `core/guards/` |
| Interceptor | `<name>.interceptor.ts` | `core/interceptors/` |
| Test | `<archivo>.spec.ts` | junto al archivo que testea |

## Anti-patrones Prohibidos

- Clases de `domain/` importando `@angular/core` u `HttpClient`
- Llamadas `HttpClient` en pages o components (van en infrastructure via use cases)
- Estado de auth duplicado fuera de `FirebaseAuthAdapter`
- `NgModule` en features nuevos (usar standalone)
- Lógica de negocio en componentes dumb
- Hardcodear URLs (usar `environment.ts`)
- Subscriptions sin `takeUntilDestroyed()` o `async pipe`

## Lineamientos completos

`.claude/docs/lineamientos/dev-guidelines.md` — Clean Code, SOLID, API REST, Seguridad, Observabilidad.
