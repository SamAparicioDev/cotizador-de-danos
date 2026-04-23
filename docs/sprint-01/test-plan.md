# Sprint 01 — Task Plan: Cotizador de Daños

**Sprint Goal:** Implementar el flujo completo de cotización de daños desde la creación de folio hasta el cálculo de prima, incluyendo el catálogo maestro de core-ohs y los módulos de ubicaciones, coberturas y datos del asegurado.

**Período:** 2026-04-19 → 2026-05-10 (3 semanas)  
**Equipo:** Backend (FastAPI), Frontend (React 19), QA  
**País:** Colombia

---

## Resumen de Specs

| Spec | Feature | Estado | Prioridad | Capa |
|------|---------|--------|-----------|------|
| SPEC-001 | Conversiones (Dashboard) | DRAFT | Media | Frontend |
| SPEC-002 | Gestión de Folio de Cotización | DRAFT | Alta | Ambas |
| SPEC-003 | Datos Generales del Asegurado | DRAFT | Alta | Ambas |
| SPEC-004 | Gestión de Ubicaciones y Layout | DRAFT | Alta | Ambas |
| SPEC-005 | Coberturas y Garantías | DRAFT | Alta | Ambas |
| SPEC-006 | Cálculo de Prima Neta y Comercial | DRAFT | Alta | Ambas |
| SPEC-007 | Catálogo de Referencia (core-ohs) | DRAFT | Alta | Backend |
| SPEC-008 | Autenticación y Roles | DRAFT | Crítica | Ambas |

> **Prerequisito:** Todas las specs deben pasar a estado `APPROVED` antes de iniciar implementación.

---

## Dependencias entre Specs

```
SPEC-008 (autenticación — prerequisito transversal)
  └── SPEC-007 (catálogos core-ohs)
        └── SPEC-002 (folio)
              ├── SPEC-003 (datos asegurado)
              │     └── SPEC-004 (ubicaciones + giro HU-06)
              │           └── SPEC-005 (coberturas)
              │                 └── SPEC-006 (cálculo prima)
              └── SPEC-001 (conversiones — independiente)
```

---

## SPEC-007 — Catálogo de Referencia core-ohs

> Base de datos maestra. Debe completarse primero para desbloquear los demás servicios.

### plataforma-core-ohs · Backend

| # | Tarea | Tipo | Estimación | Depende |
|---|-------|------|------------|---------|
| 7.BE.01 | Crear `agent_model.py` — schema Pydantic `AgentCreate`, `AgentResponse`, `AgentDocument` | Impl | S | — |
| 7.BE.02 | Crear `agent_repository.py` — insert, find_by_id, update, soft_delete, find_all_active | Impl | S | 7.BE.01 |
| 7.BE.03 | Crear `agent_service.py` — validación email único, lógica CRUD | Impl | S | 7.BE.02 |
| 7.BE.04 | Crear `agent_router.py` — endpoints GET, POST, PUT, DELETE `/v1/agents` | Impl | M | 7.BE.03 |
| 7.BE.05 | Crear `zip_code_model.py` — schema `ZipCodeResponse` con `nivel_zona`, `colonia`, `municipio`, `estado` | Impl | S | — |
| 7.BE.06 | Crear `zip_code_repository.py` — find_by_codigo_postal | Impl | XS | 7.BE.05 |
| 7.BE.07 | Crear `zip_code_router.py` — endpoint GET `/v1/zip-codes/{codigo_postal}` | Impl | S | 7.BE.06 |
| 7.BE.08 | Crear `fire_tariff_model.py` — schema `FireTariffUpsert`, `FireTariffResponse` | Impl | S | — |
| 7.BE.09 | Crear `fire_tariff_repository.py` — upsert por `clave_incendio` | Impl | S | 7.BE.08 |
| 7.BE.10 | Crear `fire_tariff_router.py` — endpoints GET, PUT `/v1/tariffs/fire` | Impl | S | 7.BE.09 |
| 7.BE.11 | Crear `zone_factor_model.py` — schema `ZoneFactorUpsert`, `ZoneFactorResponse` | Impl | S | — |
| 7.BE.12 | Crear `zone_factor_repository.py` — upsert por `nivel_zona` | Impl | S | 7.BE.11 |
| 7.BE.13 | Crear `zone_factor_router.py` — endpoints GET, PUT `/v1/zone-factors/{nivel_zona}` | Impl | S | 7.BE.12 |
| 7.BE.14 | Crear `folio_model.py` + `folio_repository.py` — generación atómica con `$inc` en `folio_sequences` | Impl | M | — |
| 7.BE.15 | Crear `folio_router.py` — endpoint POST `/v1/folios` | Impl | S | 7.BE.14 |
| 7.BE.16 | Implementar middleware de autorización por rol (Administrador / Ejecutivo) | Impl | M | — |
| 7.BE.17 | Registrar todos los routers en `main.py` de plataforma-core-ohs | Impl | XS | 7.BE.04, 7.BE.07, 7.BE.10, 7.BE.13, 7.BE.15 |
| 7.BE.18 | Seeders: cargar datos de prueba — agentes, códigos postales colombianos (110111, 760001, 050001), tarifas y factores | QA | M | 7.BE.17 |

### Tests — plataforma-core-ohs

| # | Test | Tipo |
|---|------|------|
| 7.T.01 | `test_agent_service_crea_agente_exitosamente` | Unit |
| 7.T.02 | `test_agent_service_rechaza_email_duplicado` | Unit |
| 7.T.03 | `test_agent_router_post_sin_admin_returns_403` | Integration |
| 7.T.04 | `test_agent_router_get_lista_paginada_returns_200` | Integration |
| 7.T.05 | `test_agent_router_delete_soft_delete_idempotente` | Integration |
| 7.T.06 | `test_zip_code_router_get_cp_valido_returns_nivel_zona` | Integration |
| 7.T.07 | `test_zip_code_router_get_cp_invalido_returns_400` | Integration |
| 7.T.08 | `test_zip_code_router_get_cp_no_encontrado_returns_404` | Integration |
| 7.T.09 | `test_fire_tariff_router_put_upsert_crea_nuevo` | Integration |
| 7.T.10 | `test_fire_tariff_router_put_actualiza_existente` | Integration |
| 7.T.11 | `test_fire_tariff_router_put_tasa_invalida_returns_400` | Integration |
| 7.T.12 | `test_zone_factor_router_put_upsert_retorna_200` | Integration |
| 7.T.13 | `test_zone_factor_router_put_factor_menor_1_returns_400` | Integration |
| 7.T.14 | `test_folio_repository_incrementa_atomicamente` | Unit |
| 7.T.15 | `test_folio_router_post_returns_201_con_numero_folio` | Integration |

---

## SPEC-002 — Gestión de Folio de Cotización

### plataforma-danos-back · Backend

| # | Tarea | Tipo | Estimación | Depende |
|---|-------|------|------------|---------|
| 2.BE.01 | Crear `cotizacion_model.py` — `CotizacionCreate`, `CotizacionResponse`, `CotizacionDocument` | Impl | M | — |
| 2.BE.02 | Crear `cotizacion_repository.py` — insert, find_by_folio, find_all_by_usuario, find_by_idempotency_key | Impl | M | 2.BE.01 |
| 2.BE.03 | Crear cliente HTTP interno para consumir `POST /v1/folios` de plataforma-core-ohs | Impl | S | — |
| 2.BE.04 | Crear `cotizacion_service.py` — orquestar: validar idempotencia → obtener folio → persistir | Impl | M | 2.BE.02, 2.BE.03 |
| 2.BE.05 | Crear `cotizacion_router.py` — endpoints POST, GET `/api/v1/cotizaciones` y GET `/{numero_folio}` | Impl | M | 2.BE.04 |
| 2.BE.06 | Registrar `cotizacion_router` en `main.py` | Impl | XS | 2.BE.05 |

### cotizador-danos-web · Frontend

| # | Tarea | Tipo | Estimación | Depende |
|---|-------|------|------------|---------|
| 2.FE.01 | Crear `cotizacionService.js` — `crearCotizacion`, `listarCotizaciones`, `obtenerCotizacion` | Impl | S | — |
| 2.FE.02 | Crear `useCotizaciones.js` — estado, búsqueda, paginación, creación | Impl | M | 2.FE.01 |
| 2.FE.03 | Crear `useCotizacionActiva.js` — estado global folio + estadoCotizacion para el header | Impl | S | — |
| 2.FE.04 | Crear `CotizadorDashboardPage.jsx` + CSS Module — layout dashboard `/cotizador` | Impl | M | 2.FE.02 |
| 2.FE.05 | Crear `CotizacionesTable.jsx` — tabla con paginación: Folio, Estado, Fecha Creación | Impl | S | 2.FE.02 |
| 2.FE.06 | Crear `CotizacionHeaderBar.jsx` — barra con `numeroFolio` y `estadoCotizacion` | Impl | S | 2.FE.03 |
| 2.FE.07 | Registrar ruta protegida `/cotizador` en `App.jsx` con `ProtectedRoute` | Impl | XS | 2.FE.04 |
| 2.FE.08 | Integrar `CotizacionHeaderBar` en layout del flujo | Impl | S | 2.FE.06 |

### Tests

| # | Test | Capa | Tipo |
|---|------|------|------|
| 2.T.01 | `test_cotizacion_service_crea_exitosamente` | Backend | Unit |
| 2.T.02 | `test_cotizacion_service_idempotencia_retorna_existente` | Backend | Unit |
| 2.T.03 | `test_cotizacion_service_falla_si_core_ohs_no_responde` | Backend | Unit |
| 2.T.04 | `test_cotizacion_router_post_sin_idempotency_key_returns_400` | Backend | Integration |
| 2.T.05 | `test_cotizacion_router_get_folio_no_encontrado_returns_404` | Backend | Integration |
| 2.T.06 | `test_cotizacion_router_sin_token_returns_401` | Backend | Integration |
| 2.T.07 | `CotizadorDashboard renders tabla al cargar` | Frontend | Unit |
| 2.T.08 | `CotizadorDashboard navega a general-info al crear cotizacion exitosamente` | Frontend | Unit |
| 2.T.09 | `CotizadorDashboard muestra error al fallar creacion` | Frontend | Unit |
| 2.T.10 | `CotizacionHeaderBar muestra folio y estado correctamente` | Frontend | Unit |

---

## SPEC-003 — Datos Generales del Asegurado

### plataforma-danos-back · Backend

| # | Tarea | Tipo | Estimación | Depende |
|---|-------|------|------------|---------|
| 3.BE.01 | Extender `cotizacion_model.py` — agregar `DatosAseguradoCreate`, `VigenciaCreate`, schema de extensión | Impl | M | 2.BE.01 |
| 3.BE.02 | Agregar validación de NIT/Cédula en Pydantic (`CEDULA` 8-10 dígitos, `NIT` 9 dígitos) | Impl | S | 3.BE.01 |
| 3.BE.03 | Crear `datos_generales_service.py` — validar agente en core-ohs, validar vigencia, transicionar a EN_PROCESO | Impl | M | 2.BE.04, 3.BE.01 |
| 3.BE.04 | Crear `datos_generales_router.py` — endpoint PATCH `/api/v1/cotizaciones/{numero_folio}/datos-generales` | Impl | M | 3.BE.03 |
| 3.BE.05 | Implementar validación optimistic locking (comparar `version` en request vs BD) | Impl | S | 2.BE.02 |

### cotizador-danos-web · Frontend

| # | Tarea | Tipo | Estimación | Depende |
|---|-------|------|------------|---------|
| 3.FE.01 | Crear `GeneralInfoPage.jsx` + CSS Module — formulario datos asegurado, agente, vigencia | Impl | L | 2.FE.07 |
| 3.FE.02 | Implementar normalización de identificación fiscal (trim + eliminar no numéricos) | Impl | XS | 3.FE.01 |
| 3.FE.03 | Crear dropdown de agentes cargado desde plataforma-core-ohs (`GET /v1/agents`) | Impl | S | 3.FE.01 |
| 3.FE.04 | Crear selector de fechas con bloqueo de fechas pasadas | Impl | S | 3.FE.01 |
| 3.FE.05 | Mostrar cálculo automático de cantidad de días de vigencia | Impl | XS | 3.FE.04 |
| 3.FE.06 | Manejar error HTTP 409 (versión) con modal de recarga | Impl | S | 3.FE.01 |

### Tests

| # | Test | Capa | Tipo |
|---|------|------|------|
| 3.T.01 | `test_datos_generales_service_transiciona_a_en_proceso` | Backend | Unit |
| 3.T.02 | `test_datos_generales_service_rechaza_cedula_invalida` | Backend | Unit |
| 3.T.03 | `test_datos_generales_service_rechaza_nit_invalido` | Backend | Unit |
| 3.T.04 | `test_datos_generales_service_rechaza_agente_inexistente` | Backend | Unit |
| 3.T.05 | `test_datos_generales_service_rechaza_vigencia_menor_30_dias` | Backend | Unit |
| 3.T.06 | `test_datos_generales_service_rechaza_fecha_inicio_pasada` | Backend | Unit |
| 3.T.07 | `test_datos_generales_router_conflicto_version_returns_409` | Backend | Integration |
| 3.T.08 | `GeneralInfoPage normaliza NIT con guion y envia correcto` | Frontend | Unit |
| 3.T.09 | `GeneralInfoPage muestra dias vigencia calculados` | Frontend | Unit |

---

## SPEC-004 — Gestión de Ubicaciones y Layout

### plataforma-danos-back · Backend

| # | Tarea | Tipo | Estimación | Depende |
|---|-------|------|------------|---------|
| 4.BE.01 | Extender `cotizacion_model.py` — agregar schema `UbicacionCreate`, `UbicacionDocument`, extensión del agregado | Impl | M | 2.BE.01 |
| 4.BE.02 | Crear `ubicacion_service.py` — validar CP en core-ohs, enriquecer con nivel_zona, agregar al array `ubicaciones[]` | Impl | M | 4.BE.01 |
| 4.BE.03 | Agregar lógica de edición de ubicación con revalidación de CP | Impl | M | 4.BE.02 |
| 4.BE.04 | Agregar lógica de eliminación — restricción última ubicación si estado=EN_PROCESO|CALCULADA | Impl | S | 4.BE.02 |
| 4.BE.05 | Crear `ubicacion_router.py` — endpoints POST, PUT, DELETE `/api/v1/cotizaciones/{folio}/ubicaciones` | Impl | M | 4.BE.02, 4.BE.03, 4.BE.04 |
| 4.BE.06 | Validación: codigo_postal = exactamente 6 dígitos numéricos colombianos | Impl | XS | 4.BE.01 |
| 4.BE.07 | Agregar validación de `giro.clave_incendio` al crear/editar ubicación — consultar `GET /v1/tariffs/fire/{clave}` en core-ohs; rechazar HTTP 400 si vacía, HTTP 422 si no existe | Impl | S | 4.BE.02 |
| 4.BE.08 | Propagar `giro.clave_incendio` al flujo de coberturas — asegurar que el service de coberturas puede acceder a la clave al buscar la tasa base | Impl | XS | 4.BE.07 |

### cotizador-danos-web · Frontend

| # | Tarea | Tipo | Estimación | Depende |
|---|-------|------|------------|---------|
| 4.FE.01 | Crear `LocationsPage.jsx` + CSS Module — grilla de ubicaciones | Impl | L | 2.FE.07 |
| 4.FE.02 | Crear formulario de agregar/editar ubicación con campos descripcion + codigo_postal | Impl | M | 4.FE.01 |
| 4.FE.03 | Mostrar nivel_zona resuelto automáticamente tras validar CP | Impl | S | 4.FE.02 |
| 4.FE.04 | Implementar badge "Completa" / "Incompleta" (naranja warning) por ubicación | Impl | S | 4.FE.01 |
| 4.FE.05 | Controlar estado del botón "Calcular" según ubicaciones válidas | Impl | S | 4.FE.04 |
| 4.FE.06 | Diálogo de confirmación antes de eliminar ubicación | Impl | XS | 4.FE.01 |
| 4.FE.07 | Manejar conflicto HTTP 409 con recarga automática de datos | Impl | S | 4.FE.01 |
| 4.FE.08 | Campos `giro.nombre` + `giro.clave_incendio` en formulario de ubicación; `clave_incendio` requerida antes de guardar | Impl | M | 4.FE.02 |
| 4.FE.09 | Validación inline: bloquear envío si `clave_incendio` vacía, mostrar error descriptivo | Impl | XS | 4.FE.08 |

### Tests

| # | Test | Capa | Tipo |
|---|------|------|------|
| 4.T.01 | `test_ubicacion_service_crea_con_nivel_zona_enriquecido` | Backend | Unit |
| 4.T.02 | `test_ubicacion_service_rechaza_cp_no_encontrado` | Backend | Unit |
| 4.T.03 | `test_ubicacion_service_retorna_503_si_core_ohs_no_responde` | Backend | Unit |
| 4.T.04 | `test_ubicacion_service_no_elimina_ultima_ubicacion_en_proceso` | Backend | Unit |
| 4.T.05 | `test_ubicacion_router_post_cp_invalido_returns_400` | Backend | Integration |
| 4.T.06 | `test_ubicacion_router_delete_ultima_returns_422` | Backend | Integration |
| 4.T.07 | `LocationsPage muestra badge incompleta si falta CP` | Frontend | Unit |
| 4.T.08 | `LocationsPage deshabilita boton Calcular sin ubicaciones validas` | Frontend | Unit |
| 4.T.09 | `test_ubicacion_service_valida_clave_incendio_en_core_ohs` | Backend | Unit |
| 4.T.10 | `test_ubicacion_service_rechaza_clave_incendio_vacia_returns_400` | Backend | Unit |
| 4.T.11 | `test_ubicacion_service_editar_giro_sin_cambiar_cp_no_reconsulta_zip_codes` | Backend | Unit |
| 4.T.12 | `test_ubicacion_service_clave_incendio_inexistente_en_calculo_returns_422` | Backend | Unit |
| 4.T.13 | `LocationsPage bloquea envio con clave_incendio vacia` | Frontend | Unit |

---

## SPEC-005 — Coberturas y Garantías

### plataforma-danos-back · Backend

| # | Tarea | Tipo | Estimación | Depende |
|---|-------|------|------------|---------|
| 5.BE.01 | Extender modelo — agregar `coberturas_por_ubicacion[]` al agregado | Impl | M | 4.BE.01 |
| 5.BE.02 | Crear `cobertura_service.py` — consultar tasa base desde core-ohs, validar Incendio obligatorio | Impl | M | 5.BE.01 |
| 5.BE.03 | Implementar fallback de entrada manual de tasa cuando core-ohs no responde (timeout > 5s) | Impl | S | 5.BE.02 |
| 5.BE.04 | Crear `cobertura_router.py` — endpoint PATCH `/api/v1/cotizaciones/{folio}/ubicaciones/{id}/coberturas` | Impl | M | 5.BE.02 |

### cotizador-danos-web · Frontend

| # | Tarea | Tipo | Estimación | Depende |
|---|-------|------|------------|---------|
| 5.FE.01 | Crear `TechnicalInfoPage.jsx` — checkboxlist de coberturas cargadas desde core-ohs | Impl | L | 4.FE.01 |
| 5.FE.02 | Impedir deselección de Incendio con tooltip "obligatoria" | Impl | XS | 5.FE.01 |
| 5.FE.03 | Campos suma_asegurada y deducible por cobertura seleccionada | Impl | M | 5.FE.01 |
| 5.FE.04 | Input manual de tasa base cuando core-ohs no responde (advertencia amarilla) | Impl | S | 5.FE.01 |
| 5.FE.05 | Checkboxlist de garantías por cobertura (opcionales) | Impl | M | 5.FE.01 |
| 5.FE.06 | Manejar modal de conflicto de versión HTTP 409 | Impl | S | 5.FE.01 |

### Tests

| # | Test | Capa | Tipo |
|---|------|------|------|
| 5.T.01 | `test_cobertura_service_consulta_tasa_base_exitosamente` | Backend | Unit |
| 5.T.02 | `test_cobertura_service_clave_incendio_invalida_returns_422` | Backend | Unit |
| 5.T.03 | `test_cobertura_service_suma_asegurada_cero_rechazada` | Backend | Unit |
| 5.T.04 | `test_cobertura_router_conflicto_version_returns_409` | Backend | Integration |
| 5.T.05 | `TechnicalInfoPage no permite deseleccionar Incendio` | Frontend | Unit |
| 5.T.06 | `TechnicalInfoPage muestra input manual cuando tasa no disponible` | Frontend | Unit |

---

## SPEC-006 — Cálculo de Prima Neta y Prima Comercial

### plataforma-danos-back · Backend

| # | Tarea | Tipo | Estimación | Depende |
|---|-------|------|------------|---------|
| 6.BE.01 | Extender modelo — agregar subsección `finanzas` al agregado | Impl | M | 5.BE.01 |
| 6.BE.02 | Crear `calculo_service.py` — orquestar consultas de factores y tasas, aplicar fórmula actuarial | Impl | L | 6.BE.01 |
| 6.BE.03 | Implementar deduplicación de consultas por `nivel_zona` (caché interno por request) | Impl | S | 6.BE.02 |
| 6.BE.04 | Crear `calculo_router.py` — endpoint POST `/api/v1/cotizaciones/{folio}/calcular` | Impl | M | 6.BE.02 |
| 6.BE.05 | Transicionar `estadoCotizacion → CALCULADA` al concluir cálculo exitosamente | Impl | S | 6.BE.02 |

### cotizador-danos-web · Frontend

| # | Tarea | Tipo | Estimación | Depende |
|---|-------|------|------------|---------|
| 6.FE.01 | Crear `TermsPage.jsx` — pantalla términos y condiciones con resumen financiero | Impl | L | 5.FE.01 |
| 6.FE.02 | Habilitar botón "Calcular" solo si hay ≥1 ubicación completa con Incendio | Impl | S | 6.FE.01 |
| 6.FE.03 | Mostrar desglose: prima_neta + prima_comercial + desglose por ubicación y cobertura | Impl | M | 6.FE.01 |
| 6.FE.04 | Advertencia de resumen desactualizado cuando se modifican datos post-cálculo | Impl | S | 6.FE.01 |
| 6.FE.05 | Actualizar header a estadoCotizacion=CALCULADA tras cálculo exitoso | Impl | XS | 2.FE.06 |

### Tests

| # | Test | Capa | Tipo |
|---|------|------|------|
| 6.T.01 | `test_calculo_service_calcula_prima_neta_correctamente` | Backend | Unit |
| 6.T.02 | `test_calculo_service_deduplica_consultas_por_nivel_zona` | Backend | Unit |
| 6.T.03 | `test_calculo_service_aborta_si_nivel_zona_no_encontrado` | Backend | Unit |
| 6.T.04 | `test_calculo_service_falla_atomicamente_si_core_ohs_no_responde` | Backend | Unit |
| 6.T.05 | `test_calculo_router_rechaza_suma_asegurada_cero_returns_422` | Backend | Integration |
| 6.T.06 | `test_calculo_router_conflicto_version_returns_409` | Backend | Integration |
| 6.T.07 | `TermsPage boton Calcular deshabilitado sin condiciones minimas` | Frontend | Unit |
| 6.T.08 | `TermsPage muestra advertencia si resumen puede estar desactualizado` | Frontend | Unit |

---

## SPEC-008 — Autenticación y Roles

> Prerequisito transversal. Debe completarse antes de que cualquier otro módulo pueda proteger sus rutas y endpoints.

### plataforma-danos-back · Backend

| # | Tarea | Tipo | Estimación | Depende |
|---|-------|------|------------|---------|
| 8.BE.01 | Instalar `firebase-admin` y configurar `app/auth/firebase_auth.py` — función `verify_token` como FastAPI dependency | Impl | S | — |
| 8.BE.02 | Implementar `require_role(role: str)` factory en `firebase_auth.py` — lanza HTTP 403 si rol ausente o incorrecto | Impl | S | 8.BE.01 |
| 8.BE.03 | Aplicar `require_role("Ejecutivo de Cuenta")` en todos los routers de `plataforma-danos-back` | Impl | S | 8.BE.02 |
| 8.BE.04 | Crear `scripts/assign_role.py` — asignar custom claims `{"role": "..."}` via Firebase Admin SDK | Impl | S | 8.BE.01 |

### cotizador-danos-web · Frontend

| # | Tarea | Tipo | Estimación | Depende |
|---|-------|------|------------|---------|
| 8.FE.01 | Configurar Firebase SDK — `src/firebase.js` con `initializeApp` | Impl | XS | — |
| 8.FE.02 | Crear `src/contexts/AuthContext.jsx` — `onIdTokenChanged`, token en memoria (no localStorage), role desde claims | Impl | M | 8.FE.01 |
| 8.FE.03 | Crear `src/components/ProtectedRoute.jsx` — redirige a `/login` sin usuario, a `/forbidden` si rol incorrecto | Impl | S | 8.FE.02 |
| 8.FE.04 | Crear `LoginPage.jsx` + CSS Module — formulario email/contraseña con `signInWithEmailAndPassword` | Impl | M | 8.FE.02 |
| 8.FE.05 | Crear `LogoutButton.jsx` — llama `signOut()` y limpia estado del contexto | Impl | XS | 8.FE.02 |
| 8.FE.06 | Interceptor Axios — inyectar `Authorization: Bearer <token>` en todas las solicitudes | Impl | S | 8.FE.02 |
| 8.FE.07 | Registrar rutas `/login` y `/forbidden` en `App.jsx`; envolver todas las rutas existentes con `ProtectedRoute` | Impl | S | 8.FE.03, 8.FE.04 |

### Tests

| # | Test | Capa | Tipo |
|---|------|------|------|
| 8.T.01 | `test_verify_token_retorna_decoded_token_valido` | Backend | Unit |
| 8.T.02 | `test_verify_token_lanza_401_con_token_invalido` | Backend | Unit |
| 8.T.03 | `test_verify_token_lanza_401_con_token_ausente` | Backend | Unit |
| 8.T.04 | `test_require_role_lanza_403_si_usuario_sin_rol` | Backend | Unit |
| 8.T.05 | `test_require_role_lanza_403_si_rol_incorrecto` | Backend | Unit |
| 8.T.06 | `test_assign_role_rechaza_rol_invalido` | Backend | Unit |
| 8.T.07 | `test_cotizacion_router_sin_token_returns_401` | Backend | Integration |
| 8.T.08 | `test_cotizacion_router_con_rol_administrador_returns_403` | Backend | Integration |
| 8.T.09 | `AuthContext expone token y role al autenticar usuario` | Frontend | Unit |
| 8.T.10 | `AuthContext limpia estado al cerrar sesion` | Frontend | Unit |
| 8.T.11 | `ProtectedRoute redirige a /login sin usuario autenticado` | Frontend | Unit |
| 8.T.12 | `ProtectedRoute redirige a /forbidden con rol incorrecto` | Frontend | Unit |
| 8.T.13 | `LoginPage llama signInWithEmailAndPassword con credenciales correctas` | Frontend | Unit |
| 8.T.14 | `LoginPage muestra error al recibir auth/wrong-password de Firebase` | Frontend | Unit |
| 8.T.15 | `LoginPage muestra error al recibir auth/user-not-found de Firebase` | Frontend | Unit |

---

## SPEC-001 — Conversiones (Dashboard)

### cotizador-danos-web · Frontend

| # | Tarea | Tipo | Estimación | Depende |
|---|-------|------|------------|---------|
| 1.FE.01 | Hacer clickeable la tarjeta KPI Conversiones en Dashboard y navegar a `/conversiones` | Impl | XS | — |
| 1.FE.02 | Crear `ConversionesPage.jsx` — encabezado, 4 KPIs, gráfico línea 30 días, tabla paginada | Impl | M | 1.FE.01 |
| 1.FE.03 | Registrar ruta protegida `/conversiones` en `App.jsx` | Impl | XS | 1.FE.02 |

### Tests

| # | Test | Capa | Tipo |
|---|------|------|------|
| 1.T.01 | `ConversionesKPICard navega a /conversiones al hacer click` | Frontend | Unit |
| 1.T.02 | `ConversionesPage renderiza 4 KPIs correctamente` | Frontend | Unit |
| 1.T.03 | `ProtectedRoute redirige a /login si sin autenticacion` | Frontend | Unit |

---

## Estimaciones y Capacidad

| Talla | Horas |
|-------|-------|
| XS | 1–2h |
| S | 3–4h |
| M | 5–8h |
| L | 9–16h |

### Resumen por Microservicio

| Servicio | Items | Estimación total |
|----------|-------|-----------------|
| plataforma-core-ohs (backend) | 18 impl + 15 tests | ~5 días |
| plataforma-danos-back (backend) | 29 impl + 36 tests | ~8 días |
| cotizador-danos-web (frontend) | 38 impl + 27 tests | ~7 días |
| scripts (assign_role) | 1 impl + 1 test | ~0.5 días |
| **Total** | **115 items** | **~20 días** |

> El equipo puede paralelizar backend y frontend una vez acordados los contratos API. Se recomienda iniciar con SPEC-008 (auth) y SPEC-007 (core-ohs) en paralelo como pre-requisitos críticos.

---

## Criterios de Done (Definition of Done)

- [ ] Spec en estado `APPROVED` antes de iniciar
- [ ] Código en rama feature/ con PR abierto
- [ ] Cobertura de tests ≥ 80% en lógica de negocio
- [ ] Tests unitarios e integración pasando en CI
- [ ] Sin errores de linting (ruff / ESLint)
- [ ] PR revisado y aprobado por al menos 1 reviewer
- [ ] Spec actualizada a `IN_PROGRESS` al comenzar / `IMPLEMENTED` al terminar
