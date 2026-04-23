---
description: Reglas de backend para este proyecto (Java 21 + Spring Boot 3.4 + PostgreSQL + Arquitectura Hexagonal). Se aplica automáticamente a archivos backend.
paths:
  - "backend/**"
  - "server/**"
  - "api/**"
  - "src/main/**"
---

# Reglas de Backend — Java 21 + Spring Boot 3.4 + Hexagonal

## Stack aprobado

- **Java 21** (LTS) + **Spring Boot 3.4.x**
- **Spring Web MVC** — adaptadores REST (`@RestController`)
- **Spring Data JPA** (Hibernate 6) — adaptador de persistencia
- **PostgreSQL 16+** — base de datos principal
- **Flyway** — migraciones de esquema versionadas
- **SpringDoc OpenAPI 2.x** (`springdoc-openapi-starter-webmvc-ui`) — Swagger UI
- **Spring Security 6** — SecurityFilterChain stateless, `@PreAuthorize`, BCrypt
- **JJWT 0.12.x** (`io.jsonwebtoken:jjwt-api/impl/jackson`) — generación y validación de JWT (HMAC-SHA256)
- **HikariCP** — pool de conexiones (incluido en Spring Boot)
- **Gradle** — build tool

**Prohibido:** MongoDB, Redis, Motor, Flask, FastAPI, Django, cualquier persistencia no PostgreSQL.

## Arquitectura Hexagonal (Ports & Adapters)

```
com.sofka.cotizador/
├── domain/                          ← núcleo puro, CERO dependencias de Spring/JPA
│   ├── model/                       ← agregados, entidades de dominio, value objects
│   │   ├── Cotizacion.java          ← aggregate root
│   │   ├── Ubicacion.java
│   │   └── vo/                      ← NIT.java, CodigoPostal.java, SumaAsegurada.java
│   ├── port/
│   │   ├── in/                      ← input ports (interfaces de casos de uso)
│   │   │   ├── CrearCotizacionUseCase.java
│   │   │   └── CalcularPrimaUseCase.java
│   │   └── out/                     ← output ports (interfaces de repositorios/servicios externos)
│   │       ├── CotizacionRepositoryPort.java
│   │       └── CoreOhsPort.java
│   └── service/                     ← implementaciones de input ports (lógica de dominio pura)
│       ├── CotizacionService.java
│       └── CalculoPrimaService.java
├── infrastructure/
│   ├── adapter/
│   │   ├── in/
│   │   │   └── web/                 ← driving adapters: controllers REST
│   │   │       ├── CotizacionController.java
│   │   │       └── dto/             ← request/response DTOs (records)
│   │   └── out/
│   │       ├── persistence/         ← driven adapter: JPA
│   │       │   ├── CotizacionJpaAdapter.java   ← implements CotizacionRepositoryPort
│   │       │   ├── entity/          ← @Entity JPA (solo aquí)
│   │       │   ├── mapper/          ← domain ↔ entity mapping
│   │       │   └── repository/      ← interfaces JpaRepository (solo aquí)
│   │       └── client/              ← driven adapter: HTTP externo
│   │           └── CoreOhsHttpAdapter.java     ← implements CoreOhsPort
│   └── config/                      ← Spring beans, Security, Swagger, Firebase
└── CotizadorApplication.java
```

### Regla de dependencias (obligatoria)

```
infrastructure → domain    ✅ permitido
domain → infrastructure    ❌ PROHIBIDO (rompe hexagonal)
domain → Spring            ❌ PROHIBIDO (domain es POJO puro)
```

El dominio no importa nada de `org.springframework`, `jakarta.persistence` ni `com.google.firebase`.

## Patrones de Diseño del Proyecto

### Value Objects (DDD)
Encapsulan validación de dominio. Se crean con factory method, fallan rápido:
```java
public record NIT(String value) {
    public NIT {
        if (!value.matches("\\d{9}")) throw new IllegalArgumentException("NIT debe tener 9 dígitos");
    }
}
public record CodigoPostal(String value) {
    public CodigoPostal {
        if (!value.matches("\\d{6}")) throw new IllegalArgumentException("CP debe tener 6 dígitos");
    }
}
```

### Aggregate Root
`Cotizacion` es el aggregate root. `Ubicacion` y `Cobertura` solo se modifican a través de `Cotizacion`:
```java
public class Cotizacion {
    public void agregarUbicacion(Ubicacion ubicacion) { ... }
    public void calcularPrima(ParametrosCalculo params) { ... }
    // Nunca exponer getUbicaciones().add() directamente
}
```

### Factory (creación de agregados con estado válido)
```java
public class CotizacionFactory {
    public static Cotizacion crear(String numeroFolio, DatosAsegurado asegurado) {
        return new Cotizacion(numeroFolio, EstadoCotizacion.BORRADOR, asegurado);
    }
}
```

### Command (entrada limpia a casos de uso)
```java
public record CrearCotizacionCommand(String idempotencyKey, String usuarioId) {}
public record CalcularPrimaCommand(String numeroFolio, int version) {}
```

### Strategy (motor de cálculo)
```java
public interface PrimaCalculationStrategy {
    BigDecimal calcular(SumaAsegurada suma, TasaBase tasa);
}
// Permite variantes futuras por tipo de cobertura sin romper el dominio
```

### Domain Events (transiciones de estado)
```java
public record CotizacionCalculadaEvent(String numeroFolio, BigDecimal primaNeta, BigDecimal primaComercial) {}
// CotizacionService publica el evento tras transición a CALCULADA
```

### Chain of Responsibility (validación pre-cálculo)
```java
public interface ValidacionHandler {
    void validar(Cotizacion cotizacion, ValidacionHandler siguiente);
}
// UbicacionesValidHandler → CoberturasValidHandler → FactoresValidHandler
```

## Manejo de Errores (RFC 7807 — obligatorio)

Activar en `application.yml`:
```yaml
spring:
  mvc:
    problemdetails:
      enabled: true
```

Handler global en `infrastructure/config/GlobalExceptionHandler.java`:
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

## Seguridad (JWT + Spring Security — infraestructura)

Vive en `infrastructure/config/security/`:

- `SecurityConfig.java` — `SecurityFilterChain` stateless; solo `/api/v1/auth/login` es público
- `JwtService.java` — genera y valida JWT con JJWT (HMAC-SHA256, secret por env `JWT_SECRET`)
- `JwtAuthFilter.java` — `OncePerRequestFilter`: extrae Bearer, valida firma/expiración, setea `SecurityContext`

Secreto mínimo: Base64 de 32 bytes (256 bits). Nunca hardcodeado — solo desde `${JWT_SECRET}`.

Rol en JWT como `ROLE_EJECUTIVO_CUENTA` / `ROLE_ADMINISTRADOR` para compatibilidad con `hasRole()`.

Protección por endpoint: `@PreAuthorize("hasRole('ADMINISTRADOR')")` en escrituras de core-ohs.

Ver implementación completa en SPEC-008.

## Documentación Swagger

```java
// infrastructure/config/OpenApiConfig.java
@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info().title("Cotizador de Daños API").version("v1"))
            .addSecurityItem(new SecurityRequirement().addList("BearerAuth"))
            .components(new Components().addSecuritySchemes("BearerAuth",
                new SecurityScheme().type(Type.HTTP).scheme("bearer").bearerFormat("JWT")));
    }
}
```

## Nomenclatura de Archivos

| Artefacto | Convención | Capa |
|-----------|-----------|------|
| Caso de uso (port/in) | `<Accion><Entidad>UseCase.java` | `domain/port/in/` |
| Port de salida | `<Entidad>RepositoryPort.java` | `domain/port/out/` |
| Domain service | `<Entidad>Service.java` | `domain/service/` |
| Value object | `<Concepto>.java` | `domain/model/vo/` |
| Controller | `<Entidad>Controller.java` | `infrastructure/adapter/in/web/` |
| DTO request | `<Accion><Entidad>Request.java` | `infrastructure/adapter/in/web/dto/` |
| DTO response | `<Entidad>Response.java` | `infrastructure/adapter/in/web/dto/` |
| JPA adapter | `<Entidad>JpaAdapter.java` | `infrastructure/adapter/out/persistence/` |
| JPA entity | `<Entidad>Entity.java` | `infrastructure/adapter/out/persistence/entity/` |
| Mapper | `<Entidad>Mapper.java` | `infrastructure/adapter/out/persistence/mapper/` |
| HTTP client adapter | `<Servicio>HttpAdapter.java` | `infrastructure/adapter/out/client/` |
| Test unitario | `<Clase>Test.java` | `src/test/` (misma estructura) |

## Anti-patrones Prohibidos

- Anotaciones de Spring (`@Component`, `@Service`) en clases de `domain/`
- Anotaciones JPA (`@Entity`, `@Column`) en clases de `domain/`
- Lógica de negocio en controllers o adapters
- Entidades JPA expuestas directamente como respuesta HTTP
- `Optional.get()` sin `orElseThrow()`
- `System.out.println` — usar SLF4J con `@Slf4j`
- Credenciales hardcodeadas (usar variables de entorno)
- `@Transactional` en controllers (va en domain services o JPA adapters)

## Lineamientos completos

`.claude/docs/lineamientos/dev-guidelines.md` — Clean Code, SOLID, API REST, Seguridad, Observabilidad.
