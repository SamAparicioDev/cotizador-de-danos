---
description: Reglas de Docker y docker compose para el stack OHS. Aplica a todos los servicios.
paths:
  - "**/Dockerfile"
  - "**/docker-compose*.yml"
  - "**/.dockerignore"
---

# Reglas Docker — OHS Cotizador de Daños

## Stack

| Servicio | Imagen build | Puerto | Imagen runtime |
|----------|-------------|--------|----------------|
| `plataforma-core-ohs` | `gradle:8.9-jdk21-alpine` | 8081 | `eclipse-temurin:21-jre-alpine` |
| `plataforma-danos-back` | `gradle:8.9-jdk21-alpine` | 8080 | `eclipse-temurin:21-jre-alpine` |
| `cotizador-danos-web` | `node:20-alpine` | 4200→80 | `nginx:alpine` |
| `postgres` | — | 5432 | `postgres:16-alpine` |

## Regla Obligatoria — Build Gate

**`docker compose up --build` DEBE funcionar sin errores antes de cualquier PR a `sprint-01`.**

El agente que implementa un feature es responsable de verificar:

```bash
cp .env.template .env   # completar JWT_SECRET y SERVICE_TOKEN si no existe .env
docker compose up --build -d
docker compose ps       # todos los servicios deben estar en estado "running"
docker compose logs --tail=50  # sin errores de startup
```

Si el build falla → el feature NO está completo. Corregir antes de commit final.

## Patrones Obligatorios en Dockerfiles Spring Boot

```dockerfile
# SIEMPRE multi-stage — no exponer JDK en runtime
FROM gradle:8.9-jdk21-alpine AS build
WORKDIR /app
# Copiar descriptores primero para aprovechar cache de capas
COPY build.gradle* settings.gradle* ./
RUN gradle dependencies --no-daemon -q || true
COPY src src
RUN gradle bootJar --no-daemon -x test   # -x test: tests corren en CI, no en build de imagen

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
# Usuario no-root obligatorio
RUN addgroup -S ohs && adduser -S ohs -G ohs
COPY --from=build /app/build/libs/*.jar app.jar
USER ohs
EXPOSE <puerto>
ENTRYPOINT ["java", "-jar", "app.jar"]
```

## .dockerignore Obligatorio por Servicio

Cada servicio con Dockerfile DEBE tener `.dockerignore` que excluya:
- `.gradle/`, `bin/`, `build/` (Java)
- `node_modules/`, `dist/`, `.angular/` (Node)
- `*.env`, `.env*` — nunca copiar secrets al build context

## Variables de Entorno

- **NUNCA** hardcodear secrets en Dockerfile o docker-compose.yml
- Usar `${VAR}` en compose — valor viene de `.env` (gitignoreado)
- `.env.template` en git con instrucciones de generación:
  ```bash
  JWT_SECRET=$(openssl rand -base64 32)
  SERVICE_TOKEN=$(openssl rand -base64 32)
  ```
- `.env` en `.gitignore` — nunca commitear

## .gitignore Requerido

```
.env
```

(`.env.template` sí se commitea)
