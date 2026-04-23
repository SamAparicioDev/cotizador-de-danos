---
id: SPEC-000
status: DRAFT
feature: estandares-transversales
created: 2026-04-19
updated: 2026-04-19
author: spec-generator
version: "1.0"
related-specs: [SPEC-002, SPEC-003, SPEC-004, SPEC-005, SPEC-006, SPEC-007, SPEC-008]
---

# SPEC-000 — Estándares Transversales

> Este documento define convenciones globales que aplican a **todos** los microservicios y a la SPA. Toda spec posterior asume estos estándares sin repetirlos.

---

## 1. REQUERIMIENTOS

### Historia de Usuario

**Como** equipo de desarrollo  
**Quiero** un contrato único de respuesta de errores  
**Para que** el frontend pueda manejar cualquier error de cualquier microservicio con un solo handler

---

### Reglas de Negocio

**Regla 1 — Estándar de errores: RFC 7807**  
Todos los endpoints de `plataforma-danos-back` y `plataforma-core-ohs` deben retornar errores siguiendo [RFC 7807 — Problem Details for HTTP APIs](https://www.rfc-editor.org/rfc/rfc7807).

**Regla 2 — Campos obligatorios en toda respuesta de error**

| Campo | Tipo | Descripción |
|-------|------|-------------|
| `status` | `integer` | Código HTTP numérico (400, 401, 403, 404, 409, 422, 503) |
| `title` | `string` | Descripción corta estándar del código HTTP |
| `detail` | `string` | Mensaje legible orientado al desarrollador/usuario |
| `instance` | `string` | Ruta del endpoint que generó el error (sin host) |

**Regla 3 — Campo adicional para errores de validación múltiple**  
Cuando el error proviene de validación de campos (`422 Unprocessable Entity`), se añade `errors[]`:

| Campo | Tipo | Descripción |
|-------|------|-------------|
| `errors` | `array` | Lista de errores de campo individuales |
| `errors[].field` | `string` | Ruta del campo con el error (ej. `"vigencia.fecha_inicio"`) |
| `errors[].message` | `string` | Mensaje descriptivo del error de ese campo |

**Regla 4 — El frontend lee siempre `detail` para mensajes de error al usuario**  
La SPA nunca parsea el `title` ni el `status` para generar mensajes. Solo los usa para lógica de routing (ej. redirigir a `/login` en `401`).

**Regla 5 — Títulos canónicos por código HTTP**

| Status | Title |
|--------|-------|
| 400 | Bad Request |
| 401 | Unauthorized |
| 403 | Forbidden |
| 404 | Not Found |
| 409 | Conflict |
| 422 | Unprocessable Entity |
| 503 | Service Unavailable |

---

### Criterios de Aceptación

```gherkin
Feature: Estándar de respuesta de errores RFC 7807

  Scenario: Error simple con un solo mensaje
    Dado que el backend detecta un error de negocio
    Cuando retorna una respuesta de error
    Entonces el cuerpo contiene exactamente los campos: status, title, detail, instance
    Y el Content-Type es "application/problem+json"

  Scenario: Error de validación con múltiples campos inválidos
    Dado que la solicitud tiene 2 campos con errores de validación
    Cuando el backend retorna HTTP 422
    Entonces el cuerpo incluye el campo "errors" con 2 elementos
    Y cada elemento tiene "field" y "message"

  Scenario: La SPA maneja un 401 globalmente
    Dado que el interceptor Axios recibe una respuesta con status = 401
    Cuando evalúa el error
    Entonces redirige automáticamente a /login sin importar en qué ruta esté el usuario

  Scenario: La SPA muestra el campo "detail" al usuario en un toast
    Dado que el backend retorna HTTP 422 con detail = "clave_incendio 'XXXXX' no encontrada en catálogo"
    Cuando la SPA recibe el error
    Entonces muestra un toast con el texto exacto del campo "detail"
```

---

## 2. DISEÑO

### 2.1 Esquema JSON — Error simple

```json
{
  "status": 400,
  "title": "Bad Request",
  "detail": "clave_incendio es requerida",
  "instance": "/api/v1/cotizaciones/COT-000123/ubicaciones"
}
```

### 2.2 Esquema JSON — Error de validación múltiple

```json
{
  "status": 422,
  "title": "Unprocessable Entity",
  "detail": "La solicitud contiene campos inválidos",
  "instance": "/api/v1/cotizaciones/COT-000123/datos-generales",
  "errors": [
    { "field": "vigencia.fecha_inicio", "message": "No puede ser una fecha pasada" },
    { "field": "asegurado.numero_identificacion", "message": "NIT debe tener 9 dígitos" }
  ]
}
```

### 2.3 Esquema JSON — Errores frecuentes del proyecto

```json
// 401 — Token ausente o inválido
{
  "status": 401,
  "title": "Unauthorized",
  "detail": "Token inválido o ausente",
  "instance": "/api/v1/cotizaciones"
}

// 403 — Rol insuficiente
{
  "status": 403,
  "title": "Forbidden",
  "detail": "Permiso denegado: rol insuficiente",
  "instance": "/api/v1/cotizaciones"
}

// 403 — Sin rol asignado
{
  "status": 403,
  "title": "Forbidden",
  "detail": "Usuario sin rol asignado. Contacte al administrador.",
  "instance": "/api/v1/cotizaciones"
}

// 404 — Recurso no encontrado
{
  "status": 404,
  "title": "Not Found",
  "detail": "Cotización 'COT-999999' no encontrada",
  "instance": "/api/v1/cotizaciones/COT-999999"
}

// 409 — Conflicto de versión (optimistic locking)
{
  "status": 409,
  "title": "Conflict",
  "detail": "El documento fue modificado por otro usuario. Recargue e intente de nuevo.",
  "instance": "/api/v1/cotizaciones/COT-000123/datos-generales"
}

// 503 — Dependencia externa no disponible
{
  "status": 503,
  "title": "Service Unavailable",
  "detail": "plataforma-core-ohs no está disponible. Intente más tarde.",
  "instance": "/api/v1/cotizaciones/COT-000123/calcular"
}
```

### 2.4 Implementación Backend — Spring Boot 3.4

Spring Boot 3.x tiene soporte nativo para RFC 7807 vía `ProblemDetail`. Activar en `application.yml`:

```yaml
spring:
  mvc:
    problemdetails:
      enabled: true
```

#### Handler global (`infrastructure/config/GlobalExceptionHandler.java`)

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ProblemDetail> handleDomain(
            ResponseStatusException ex, HttpServletRequest req) {
        ProblemDetail pd = ProblemDetail.forStatus(ex.getStatusCode());
        pd.setDetail(ex.getReason());
        pd.setProperty("instance", req.getRequestURI());
        return ResponseEntity.status(ex.getStatusCode())
                .contentType(MediaType.valueOf("application/problem+json"))
                .body(pd);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest req) {
        var errors = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> Map.of("field", e.getField(), "message", e.getDefaultMessage()))
                .toList();
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.UNPROCESSABLE_ENTITY);
        pd.setDetail("La solicitud contiene campos inválidos");
        pd.setProperty("instance", req.getRequestURI());
        pd.setProperty("errors", errors);
        return ResponseEntity.unprocessableEntity()
                .contentType(MediaType.valueOf("application/problem+json"))
                .body(pd);
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ProblemDetail> handleConflict(HttpServletRequest req) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        pd.setDetail("El documento fue modificado por otro usuario. Recargue e intente de nuevo.");
        pd.setProperty("instance", req.getRequestURI());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .contentType(MediaType.valueOf("application/problem+json"))
                .body(pd);
    }
}
```

> El mismo `GlobalExceptionHandler.java` se replica en `plataforma-danos-back` **y** en `plataforma-core-ohs`.

### 2.5 Implementación Frontend — Angular HttpClient interceptor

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
      // Exponer objeto RFC 7807 para que los componentes lean `detail` y `errors`
      return throwError(() => error.error);
    })
  );
};
```

Registrar en `core/config/app.config.ts`:
```typescript
export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),
    provideHttpClient(withInterceptors([authInterceptor]))
  ]
};
```

> Todos los repositorios HTTP de la capa `infrastructure/` usan `HttpClient` inyectado. El interceptor aplica automáticamente a todas las solicitudes.

---

## 3. LISTA DE TAREAS

### Backend — plataforma-danos-back

- [ ] Habilitar `spring.mvc.problemdetails.enabled=true` en `application.yml`
- [ ] Crear `infrastructure/config/GlobalExceptionHandler.java` con handlers para `ResponseStatusException`, `MethodArgumentNotValidException`, `OptimisticLockingFailureException`
- [ ] Test: `GlobalExceptionHandlerTest#handleResponseStatus_retorna_rfc7807`
- [ ] Test: `GlobalExceptionHandlerTest#handleValidation_retorna_errors_array`
- [ ] Test: `GlobalExceptionHandlerTest#handleConflict_retorna_409`

### Backend — plataforma-core-ohs

- [ ] Habilitar `spring.mvc.problemdetails.enabled=true` en `application.yml`
- [ ] Crear `infrastructure/config/GlobalExceptionHandler.java` (réplica)
- [ ] Test: `GlobalExceptionHandlerTest#handleResponseStatus_retorna_rfc7807`

### Frontend — cotizador-danos-web

- [ ] Crear `core/interceptors/auth.interceptor.ts` con inyección de token y manejo de errores RFC 7807
- [ ] Registrar `authInterceptor` en `provideHttpClient(withInterceptors([authInterceptor]))` en `app.config.ts`
- [ ] Test: `auth.interceptor.spec.ts — redirige a /login en respuesta 401`
- [ ] Test: `auth.interceptor.spec.ts — expone detail y errors del objeto RFC 7807`
