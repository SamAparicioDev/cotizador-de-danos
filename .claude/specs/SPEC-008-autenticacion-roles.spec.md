---
id: SPEC-008
status: IMPLEMENTED
feature: autenticacion-roles
created: 2026-04-19
updated: 2026-04-20
country: Colombia
author: spec-generator
version: "2.0"
related-specs: [SPEC-002, SPEC-003, SPEC-007]
branch: feature/SPEC-008-autenticacion-roles
---

# Spec: Autenticación y Roles — JWT + Spring Security

> **Estado:** `DRAFT` → aprobar con `status: APPROVED` antes de iniciar implementación.
> **Ciclo de vida:** DRAFT → APPROVED → IN_PROGRESS → IMPLEMENTED → DEPRECATED

---

## 1. REQUERIMIENTOS

### Descripción

Esta épica cubre el sistema de autenticación y autorización por roles para el Cotizador de Daños. La autenticación se implementa con **JWT firmado (HMAC-SHA256)** generado por el propio backend (`plataforma-danos-back`). La autorización se controla mediante el claim `role` embebido en el token. Spring Security protege todos los endpoints mediante un filtro stateless. La SPA recibe el JWT en el login, lo almacena en memoria y lo envía en el header `Authorization: Bearer <token>` en cada request.

### Requerimiento de Negocio

El sistema tiene dos tipos de usuarios con permisos distintos:

- **Ejecutivo de Cuenta**: puede crear cotizaciones, capturar datos, consultar catálogos (solo lectura).
- **Administrador del Sistema**: puede gestionar catálogos maestros en `plataforma-core-ohs` (agentes, tarifas, factores, códigos postales).

Los usuarios se almacenan en PostgreSQL con contraseña hasheada (BCrypt). El proceso de creación de usuarios es administrativo (script o panel futuro). El JWT contiene `sub` (userId), `email` y `role`, con expiración de 8 horas.

---

### Historias de Usuario

#### HU-01: Iniciar sesión con email y contraseña

```
Como:        Usuario registrado (Ejecutivo de Cuenta o Administrador)
Quiero:      autenticarme con mi email y contraseña
Para:        obtener un JWT con mi rol que me permite usar el sistema

Prioridad:   Alta
Estimación:  S
Dependencias: Ninguna
Capa:        Ambas
```

#### Criterios de Aceptación — HU-01

**Happy Path**
```gherkin
CRITERIO-1.1: Login exitoso con credenciales válidas
  Dado que:  el usuario tiene cuenta activa en PostgreSQL con email y contraseña
  Cuando:    POST /api/v1/auth/login con { "email": "...", "password": "..." }
  Entonces:  el backend retorna HTTP 200 con { "token": "<jwt>", "role": "<rol>", "expiresAt": "<iso8601>" }
  Y:         la SPA almacena el token en memoria (signal, no localStorage)
  Y:         redirige al usuario a /cotizador (Ejecutivo) o /admin (Administrador)
```

**Error Path**
```gherkin
CRITERIO-1.2: Credenciales incorrectas son rechazadas
  Dado que:  el usuario ingresa email o contraseña incorrectos
  Cuando:    POST /api/v1/auth/login
  Entonces:  el backend retorna HTTP 401 con detail "Credenciales inválidas"
  Y:         no se genera ningún token
  Y:         la SPA muestra mensaje de error en el formulario

CRITERIO-1.3: Usuario inactivo no puede autenticarse
  Dado que:  el usuario existe en BD pero tiene active = false
  Cuando:    POST /api/v1/auth/login con credenciales correctas
  Entonces:  el backend retorna HTTP 403 con detail "Usuario inactivo. Contacte al administrador."
```

**Edge Case**
```gherkin
CRITERIO-1.4: Token expirado obliga re-autenticación
  Dado que:  el usuario tiene JWT con exp vencido (8 horas)
  Cuando:    envía cualquier request con el token expirado
  Entonces:  el backend retorna HTTP 401 con detail "Token expirado"
  Y:         la SPA detecta el 401 global y redirige a /login sin perder la URL destino
```

---

#### HU-02: Proteger rutas de la SPA según rol

```
Como:        Sistema (SPA)
Quiero:      restringir el acceso a rutas según el rol del usuario autenticado
Para:        garantizar que cada usuario solo vea lo que le corresponde

Prioridad:   Alta
Estimación:  M
Dependencias: HU-01
Capa:        Frontend
```

#### Criterios de Aceptación — HU-02

**Happy Path**
```gherkin
CRITERIO-2.1: Ejecutivo de Cuenta accede al flujo de cotización
  Dado que:  el usuario autenticado tiene role = "EJECUTIVO_CUENTA" en el JWT
  Cuando:    navega a /cotizador o cualquier ruta /quotes/{folio}/*
  Entonces:  la SPA renderiza la pantalla correspondiente sin restricción

CRITERIO-2.2: Administrador accede al panel de catálogos
  Dado que:  el usuario autenticado tiene role = "ADMINISTRADOR" en el JWT
  Cuando:    navega a /admin
  Entonces:  la SPA renderiza el panel de administración de catálogos
```

**Error Path**
```gherkin
CRITERIO-2.3: Usuario sin autenticación es redirigido a login
  Dado que:  un usuario no autenticado intenta acceder a cualquier ruta protegida
  Cuando:    el AuthGuard evalúa el estado de sesión
  Entonces:  redirige a /login preservando la URL destino en el router state

CRITERIO-2.4: Ejecutivo de Cuenta no puede acceder a rutas de administración
  Dado que:  el usuario tiene role = "EJECUTIVO_CUENTA"
  Cuando:    intenta acceder a /admin
  Entonces:  la SPA muestra pantalla 403 (Acceso denegado)
  Y:         no renderiza ningún contenido de administración
```

**Edge Case**
```gherkin
CRITERIO-2.5: Administrador intenta acceder al flujo de cotización
  Dado que:  el usuario tiene role = "ADMINISTRADOR"
  Cuando:    intenta acceder a /cotizador
  Entonces:  la SPA muestra pantalla 403 o redirige a /admin
```

---

#### HU-03: Verificar JWT y rol en cada request del backend

```
Como:        plataforma-danos-back y plataforma-core-ohs
Quiero:      verificar el JWT y el rol del usuario en cada endpoint protegido
Para:        garantizar que solo usuarios autorizados puedan ejecutar operaciones

Prioridad:   Alta
Estimación:  M
Dependencias: HU-01
Capa:        Backend
```

#### Criterios de Aceptación — HU-03

**Happy Path**
```gherkin
CRITERIO-3.1: Request con JWT válido es procesado
  Dado que:  el cliente envía Authorization: Bearer <jwt_valido>
  Cuando:    JwtAuthFilter valida la firma y extrae los claims
  Entonces:  Spring Security context tiene el Authentication con role como GrantedAuthority
  Y:         permite continuar al handler del endpoint

CRITERIO-3.2: Endpoint de solo-Administrador es accesible con rol correcto
  Dado que:  el JWT tiene claim role = "ADMINISTRADOR"
  Cuando:    el request llega a un endpoint anotado @PreAuthorize("hasRole('ADMINISTRADOR')")
  Entonces:  Spring Security permite la ejecución
```

**Error Path**
```gherkin
CRITERIO-3.3: Token ausente o malformado retorna 401
  Dado que:  el request llega sin header Authorization o con JWT con firma inválida
  Cuando:    JwtAuthFilter intenta verificar el token
  Entonces:  retorna HTTP 401 RFC-7807 con detail "Token inválido o ausente"
  Y:         no ejecuta ninguna lógica de negocio

CRITERIO-3.4: JWT válido pero rol insuficiente retorna 403
  Dado que:  el JWT es válido pero role = "EJECUTIVO_CUENTA"
  Cuando:    el request llega a un endpoint que requiere role = "ADMINISTRADOR"
  Entonces:  retorna HTTP 403 RFC-7807 con detail "Permiso denegado: rol insuficiente"
```

**Edge Case**
```gherkin
CRITERIO-3.5: JWT sin claim role retorna 403
  Dado que:  el JWT es válido pero no contiene el claim role
  Cuando:    JwtAuthFilter parsea los claims
  Entonces:  retorna HTTP 403 con detail "Usuario sin rol asignado. Contacte al administrador."
```

---

#### HU-04: Crear usuario con rol (script administrativo)

```
Como:        Administrador del Sistema
Quiero:      crear usuarios nuevos con email, contraseña y rol
Para:        que puedan autenticarse con los permisos correctos

Prioridad:   Alta
Estimación:  S
Dependencias: Migración DB (tabla users)
Capa:        Backend (script administrativo)
```

#### Criterios de Aceptación — HU-04

**Happy Path**
```gherkin
CRITERIO-4.1: Crear usuario Ejecutivo de Cuenta exitosamente
  Dado que:  se ejecuta el script con email, contraseña y role = "EJECUTIVO_CUENTA"
  Cuando:    el script inserta en la tabla users con password hasheado (BCrypt)
  Entonces:  el usuario puede autenticarse en POST /api/v1/auth/login
  Y:         el script registra en consola "Usuario creado exitosamente: <email>"

CRITERIO-4.2: Crear usuario Administrador exitosamente
  Dado que:  se ejecuta el script con role = "ADMINISTRADOR"
  Cuando:    el script inserta el registro
  Entonces:  el usuario puede acceder a endpoints de administración
```

**Error Path**
```gherkin
CRITERIO-4.3: Email duplicado retorna error claro
  Dado que:  ya existe un usuario con el mismo email
  Cuando:    se intenta crear otro con el mismo email
  Entonces:  el script falla con mensaje "Email ya registrado: <email>"
  Y:         no se inserta ningún registro
```

---

#### HU-05: Cerrar sesión

```
Como:        Usuario autenticado
Quiero:      cerrar sesión de forma segura
Para:        evitar accesos no autorizados al dejar el equipo desatendido

Prioridad:   Media
Estimación:  XS
Dependencias: HU-01
Capa:        Frontend
```

#### Criterios de Aceptación — HU-05

**Happy Path**
```gherkin
CRITERIO-5.1: Cierre de sesión exitoso
  Dado que:  el usuario está autenticado y hace clic en "Cerrar sesión"
  Cuando:    la SPA invoca authService.logout()
  Entonces:  la SPA limpia el token y rol del signal en memoria
  Y:         redirige a /login
  Y:         las rutas protegidas ya no son accesibles sin nueva autenticación
  Nota:      el JWT sigue siendo técnicamente válido hasta expirar (stateless)
             — la expiración corta (8h) mitiga el riesgo
```

---

### Reglas de Negocio

1. **Roles válidos**: Solo existen dos roles: `EJECUTIVO_CUENTA` y `ADMINISTRADOR`. Se almacenan como claim `role` en el JWT y como enum en PostgreSQL.

2. **Token en memoria únicamente**: El JWT NO se almacena en localStorage ni sessionStorage. Solo en el signal `AuthService.token` (Angular). Al refrescar la página el usuario debe re-autenticarse.

3. **Sin refresh token en v1**: El JWT expira en 8 horas. No existe endpoint de refresh en esta versión. El usuario debe hacer login nuevamente.

4. **Contraseña hasheada con BCrypt**: Nunca se almacena la contraseña en texto plano. Se usa `BCryptPasswordEncoder` de Spring Security (strength = 12).

5. **Endpoint `/api/v1/auth/login` es público**: Es el único endpoint sin autenticación. Todos los demás requieren JWT válido.

6. **userId como identidad de auditoría**: El `sub` del JWT (UUID del usuario) se usa como `usuario_modifico` en todas las operaciones de escritura (SPEC-002, SPEC-003, SPEC-004, SPEC-005, SPEC-006).

7. **403 sin claim role**: Un JWT válido sin el claim `role` retorna HTTP 403, no 401. El usuario está autenticado pero no autorizado.

8. **plataforma-core-ohs**: Comparte la misma lógica de validación JWT. Usa la misma clave secreta (`JWT_SECRET`) en ambos microservicios. El secreto se inyecta por variable de entorno.

9. **Comunicación backend-a-backend**: `plataforma-danos-back` llama a `plataforma-core-ohs` con un header interno `X-Service-Token` (valor estático en variable de entorno), no con el JWT del usuario.

---

## 2. DISEÑO

### Modelo de Datos

#### Migración: `V009__create_users_table.sql`

```sql
CREATE TABLE users (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email       VARCHAR(255) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,    -- BCrypt hash
    role        VARCHAR(50)  NOT NULL,    -- 'EJECUTIVO_CUENTA' | 'ADMINISTRADOR'
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_users_email ON users(email);
```

---

### Dependencias Gradle (`build.gradle`)

```groovy
dependencies {
    // Spring Security (incluido en spring-boot-starter-security)
    implementation 'org.springframework.boot:spring-boot-starter-security'

    // JWT — JJWT
    implementation 'io.jsonwebtoken:jjwt-api:0.12.6'
    runtimeOnly    'io.jsonwebtoken:jjwt-impl:0.12.6'
    runtimeOnly    'io.jsonwebtoken:jjwt-jackson:0.12.6'

    // Test
    testImplementation 'org.springframework.security:spring-security-test'
}
```

---

### Arquitectura de Seguridad Backend

```
infrastructure/config/security/
├── SecurityConfig.java          ← SecurityFilterChain, BCryptPasswordEncoder bean
├── JwtService.java              ← generate + validate JWT (JJWT)
├── JwtAuthFilter.java           ← OncePerRequestFilter: extrae y valida token
└── UserDetailsServiceImpl.java  ← carga usuario de PostgreSQL para Spring Security

infrastructure/adapter/in/web/
└── AuthController.java          ← POST /api/v1/auth/login (público)

infrastructure/adapter/out/persistence/
└── UserJpaAdapter.java          ← implements UserRepositoryPort

domain/
├── model/User.java              ← entidad de dominio (sin anotaciones Spring/JPA)
├── model/vo/Role.java           ← enum EJECUTIVO_CUENTA, ADMINISTRADOR
└── port/out/UserRepositoryPort.java
```

---

### Implementación Backend

#### `JwtService.java`

```java
// infrastructure/config/security/JwtService.java
@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration-hours:8}")
    private long expirationHours;

    private SecretKey signingKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }

    public String generateToken(UUID userId, String email, Role role) {
        Instant now = Instant.now();
        return Jwts.builder()
            .subject(userId.toString())
            .claim("email", email)
            .claim("role", role.name())
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plus(expirationHours, ChronoUnit.HOURS)))
            .signWith(signingKey())
            .compact();
    }

    public Claims validateAndExtract(String token) {
        return Jwts.parser()
            .verifyWith(signingKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }
}
```

#### `JwtAuthFilter.java`

```java
// infrastructure/config/security/JwtAuthFilter.java
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            chain.doFilter(request, response);
            return;
        }
        try {
            Claims claims = jwtService.validateAndExtract(header.substring(7));
            String role = claims.get("role", String.class);
            if (role == null) {
                response.sendError(403, "Usuario sin rol asignado. Contacte al administrador.");
                return;
            }
            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                claims.getSubject(),
                null,
                List.of(new SimpleGrantedAuthority("ROLE_" + role))
            );
            SecurityContextHolder.getContext().setAuthentication(auth);
            chain.doFilter(request, response);
        } catch (ExpiredJwtException e) {
            response.sendError(401, "Token expirado");
        } catch (JwtException e) {
            response.sendError(401, "Token inválido o ausente");
        }
    }
}
```

#### `SecurityConfig.java`

```java
// infrastructure/config/security/SecurityConfig.java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/v1/auth/login").permitAll()
                .requestMatchers("/actuator/health").permitAll()
                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**").permitAll()
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
            .build();
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
```

#### `AuthController.java`

```java
// infrastructure/adapter/in/web/AuthController.java
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final LoginUseCase loginUseCase;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResult result = loginUseCase.execute(
            new LoginCommand(request.email(), request.password())
        );
        return ResponseEntity.ok(new LoginResponse(result.token(), result.role(), result.expiresAt()));
    }
}

// DTOs
public record LoginRequest(
    @NotBlank @Email String email,
    @NotBlank String password
) {}

public record LoginResponse(String token, String role, Instant expiresAt) {}
```

#### Uso de `@PreAuthorize` en controllers

```java
// Endpoints de plataforma-core-ohs que requieren Administrador:
@PreAuthorize("hasRole('ADMINISTRADOR')")
@PostMapping("/v1/agents")
public ResponseEntity<AgentResponse> createAgent(...) { ... }

// Endpoints accesibles por cualquier rol autenticado:
@GetMapping("/v1/agents")
public ResponseEntity<List<AgentResponse>> listAgents(...) { ... }
// (protegido por .anyRequest().authenticated() en SecurityConfig)
```

#### Variables de entorno requeridas

```yaml
# application.yml
jwt:
  secret: ${JWT_SECRET}        # Base64, min 256-bit (32 bytes → 44 chars Base64)
  expiration-hours: 8
```

```env
# .env.template
JWT_SECRET=<base64_256bit_secret>
SERVICE_TOKEN=<token_interno_backend_a_backend>
```

---

### Script de Creación de Usuarios

```java
// scripts/CreateUserRunner.java
// Uso: ./gradlew runCreateUser --args="user@email.com SecurePass123! EJECUTIVO_CUENTA"
@SpringBootApplication
@RequiredArgsConstructor
public class CreateUserRunner implements CommandLineRunner {

    private final UserRepositoryPort userRepository;
    private final BCryptPasswordEncoder encoder;

    private static final Set<String> VALID_ROLES = Set.of("EJECUTIVO_CUENTA", "ADMINISTRADOR");

    public static void main(String[] args) {
        SpringApplication.run(CreateUserRunner.class, args);
    }

    @Override
    public void run(String... args) {
        if (args.length < 3) {
            System.err.println("Uso: CreateUserRunner <email> <password> <role>");
            return;
        }
        String email = args[0], password = args[1], role = args[2];
        if (!VALID_ROLES.contains(role))
            throw new IllegalArgumentException("Rol inválido. Válidos: " + VALID_ROLES);
        if (userRepository.existsByEmail(email))
            throw new IllegalStateException("Email ya registrado: " + email);

        userRepository.save(new User(UUID.randomUUID(), email, encoder.encode(password),
                Role.valueOf(role), true, Instant.now()));
        System.out.println("Usuario creado exitosamente: " + email);
    }
}
```

---

### Adaptador de Autenticación Angular (`cotizador-danos-web`)

```typescript
// infrastructure/auth/auth.service.ts
@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);

  readonly token = signal<string | null>(null);
  readonly role  = signal<string | null>(null);
  readonly loading = signal(false);

  get isAuthenticated(): boolean { return this.token() !== null; }

  login(email: string, password: string): Observable<void> {
    this.loading.set(true);
    return this.http.post<LoginResponse>('/api/v1/auth/login', { email, password }).pipe(
      tap(res => {
        this.token.set(res.token);
        this.role.set(res.role);
        this.router.navigate(res.role === 'ADMINISTRADOR' ? ['/admin'] : ['/cotizador']);
      }),
      map(() => void 0),
      finalize(() => this.loading.set(false))
    );
  }

  logout(): void {
    this.token.set(null);
    this.role.set(null);
    this.router.navigate(['/login']);
  }
}

interface LoginResponse { token: string; role: string; expiresAt: string; }
```

#### Interceptor HTTP Angular

```typescript
// core/interceptors/auth.interceptor.ts
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  const token = auth.token();
  const authReq = token
    ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : req;

  return next(authReq).pipe(
    catchError((err: HttpErrorResponse) => {
      if (err.status === 401) {
        auth.logout();
        router.navigate(['/login'], { queryParams: { returnUrl: router.url } });
      }
      return throwError(() => err);
    })
  );
};
```

#### Guards Angular

```typescript
// core/guards/auth.guard.ts
export const authGuard: CanActivateFn = (_, state) => {
  const auth   = inject(AuthService);
  const router = inject(Router);
  return auth.isAuthenticated
    ? true
    : router.createUrlTree(['/login'], { queryParams: { returnUrl: state.url } });
};

// core/guards/role.guard.ts
export const roleGuard = (requiredRole: string): CanActivateFn => () => {
  const auth   = inject(AuthService);
  const router = inject(Router);
  return auth.role() === requiredRole ? true : router.createUrlTree(['/forbidden']);
};
```

Uso en `app.routes.ts`:
```typescript
export const routes: Routes = [
  { path: 'login',     component: LoginPage },
  { path: 'forbidden', component: ForbiddenPage },
  {
    path: 'cotizador',
    canActivate: [authGuard, roleGuard('EJECUTIVO_CUENTA')],
    loadComponent: () => import('./ui/cotizador/cotizador.page')
  },
  {
    path: 'admin',
    canActivate: [authGuard, roleGuard('ADMINISTRADOR')],
    loadComponent: () => import('./ui/admin/admin.page')
  }
];
```

---

### API Endpoints

| Método | Endpoint | Autenticación | Rol requerido |
|--------|----------|--------------|---------------|
| `POST` | `/api/v1/auth/login` | ❌ Público | — |

**Headers requeridos en todos los endpoints protegidos:**
```
Authorization: Bearer <jwt>
```

**Roles requeridos por endpoint:**

| Microservicio | Endpoint | Rol requerido |
|--------------|----------|---------------|
| plataforma-danos-back | `POST /api/v1/cotizaciones` | `EJECUTIVO_CUENTA` |
| plataforma-danos-back | `GET /api/v1/cotizaciones` | `EJECUTIVO_CUENTA` |
| plataforma-danos-back | `PATCH .../datos-generales` | `EJECUTIVO_CUENTA` |
| plataforma-danos-back | `POST .../ubicaciones` | `EJECUTIVO_CUENTA` |
| plataforma-danos-back | `POST .../calcular` | `EJECUTIVO_CUENTA` |
| plataforma-core-ohs | `GET /v1/agents` | Cualquier rol autenticado |
| plataforma-core-ohs | `POST /v1/agents` | `ADMINISTRADOR` |
| plataforma-core-ohs | `PUT /v1/agents/{id}` | `ADMINISTRADOR` |
| plataforma-core-ohs | `DELETE /v1/agents/{id}` | `ADMINISTRADOR` |
| plataforma-core-ohs | `GET /v1/zip-codes/{cp}` | Cualquier rol autenticado |
| plataforma-core-ohs | `PUT /v1/tariffs/fire/{clave}` | `ADMINISTRADOR` |
| plataforma-core-ohs | `GET /v1/tariffs/fire` | Cualquier rol autenticado |
| plataforma-core-ohs | `PUT /v1/zone-factors/{nivel}` | `ADMINISTRADOR` |
| plataforma-core-ohs | `GET /v1/zone-factors/{nivel}` | Cualquier rol autenticado |
| plataforma-core-ohs | `POST /v1/folios` | `X-Service-Token` (backend interno) |

---

## 3. LISTA DE TAREAS

### plataforma-danos-back

#### Base de Datos
- [ ] Crear migración `V009__create_users_table.sql`

#### Implementación
- [ ] Añadir dependencias JJWT y spring-boot-starter-security en `build.gradle`
- [ ] Crear `domain/model/vo/Role.java` — enum `EJECUTIVO_CUENTA`, `ADMINISTRADOR`
- [ ] Crear `domain/model/User.java` — entidad de dominio sin Spring/JPA
- [ ] Crear `domain/port/out/UserRepositoryPort.java`
- [ ] Crear `domain/port/in/LoginUseCase.java` + `LoginCommand.java` + `LoginResult.java`
- [ ] Crear `domain/service/LoginService.java` — valida password con BCrypt, genera JWT
- [ ] Crear `infrastructure/config/security/JwtService.java` — generate + validate
- [ ] Crear `infrastructure/config/security/JwtAuthFilter.java` — OncePerRequestFilter
- [ ] Crear `infrastructure/config/security/SecurityConfig.java` — SecurityFilterChain stateless
- [ ] Crear `infrastructure/adapter/in/web/AuthController.java` — POST /api/v1/auth/login
- [ ] Crear `infrastructure/adapter/out/persistence/UserJpaAdapter.java`
- [ ] Crear `infrastructure/adapter/out/persistence/entity/UserEntity.java`
- [ ] Crear `scripts/CreateUserRunner.java` — CommandLineRunner
- [ ] Añadir `JWT_SECRET` y `SERVICE_TOKEN` a `application.yml` y `.env.template`

#### Tests
- [ ] `JwtServiceTest#generateToken_retornaTokenFirmado`
- [ ] `JwtServiceTest#validateAndExtract_tokenValido_retornaClaims`
- [ ] `JwtServiceTest#validateAndExtract_tokenExpirado_lanzaExpiredJwtException`
- [ ] `JwtServiceTest#validateAndExtract_firmaInvalida_lanzaJwtException`
- [ ] `JwtAuthFilterTest#doFilter_sinHeader_continuaSinAuth`
- [ ] `JwtAuthFilterTest#doFilter_tokenValido_setAuthEnContext`
- [ ] `JwtAuthFilterTest#doFilter_tokenExpirado_retorna401`
- [ ] `JwtAuthFilterTest#doFilter_sinClaimRole_retorna403`
- [ ] `LoginServiceTest#execute_credencialesValidas_retornaToken`
- [ ] `LoginServiceTest#execute_passwordIncorrecto_lanza401`
- [ ] `LoginServiceTest#execute_usuarioInactivo_lanza403`
- [ ] `AuthControllerTest#login_credencialesValidas_retorna200ConToken` (@WebMvcTest)
- [ ] `AuthControllerTest#login_credencialesInvalidas_retorna401` (@WebMvcTest)
- [ ] `CreateUserRunnerTest#run_rolInvalido_lanzaIllegalArgument`
- [ ] `CreateUserRunnerTest#run_emailDuplicado_lanzaIllegalState`

### plataforma-core-ohs

#### Implementación
- [ ] Añadir mismas dependencias JJWT y Spring Security en `build.gradle`
- [ ] Copiar `JwtService.java`, `JwtAuthFilter.java`, `SecurityConfig.java` (misma lógica, mismo secreto)
- [ ] Aplicar `@PreAuthorize("hasRole('ADMINISTRADOR')")` en endpoints de escritura
- [ ] Implementar validación de `X-Service-Token` para endpoint `/v1/folios`
- [ ] Añadir `JWT_SECRET` y `SERVICE_TOKEN` a configuración

#### Tests
- [ ] Tests de filtro y SecurityConfig idénticos a plataforma-danos-back

### cotizador-danos-web (Frontend)

#### Implementación
- [ ] Crear `infrastructure/auth/auth.service.ts` — signals `token`, `role`, `loading`; métodos `login`, `logout`
- [ ] Crear `core/interceptors/auth.interceptor.ts` — inyecta Bearer, maneja 401 global
- [ ] Crear `core/guards/auth.guard.ts`
- [ ] Crear `core/guards/role.guard.ts` — factory por rol
- [ ] Crear `ui/auth/pages/login.page.ts` + `.html` + `.css`
- [ ] Crear `ui/auth/pages/forbidden.page.ts`
- [ ] Registrar rutas en `app.routes.ts` con guards aplicados
- [ ] Registrar `authInterceptor` en `app.config.ts`
- [ ] **Eliminar** Firebase JS SDK si existía

#### Tests
- [ ] `AuthService — actualiza signals al hacer login exitoso`
- [ ] `AuthService — limpia signals al hacer logout`
- [ ] `authGuard — redirige a /login sin token`
- [ ] `roleGuard — redirige a /forbidden con rol incorrecto`
- [ ] `roleGuard — permite acceso con rol correcto`
- [ ] `authInterceptor — añade header Authorization con Bearer token`
- [ ] `authInterceptor — redirige a /login en respuesta 401`
- [ ] `LoginPage — llama login con email y password`
- [ ] `LoginPage — muestra error con credenciales incorrectas`

### QA
- [ ] Verificar que todos los endpoints retornan 401 sin token
- [ ] Verificar que endpoints de Administrador retornan 403 con token de Ejecutivo
- [ ] Verificar que token expirado retorna 401 y SPA redirige a login
- [ ] Verificar que usuario inactivo retorna 403 en login
- [ ] Verificar que JWT generado contiene claims: sub, email, role, iat, exp
