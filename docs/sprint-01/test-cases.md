# Test Cases — Sprint 01: Cotizador de Daños

> **Formato:** Gherkin (Dado/Cuando/Entonces)  
> **Base:** Criterios de aceptación de SPEC-001 a SPEC-007  
> **País:** Colombia  
> **Uso previsto:** Fundamento para tests unitarios y de integración por spec  
>
> **Tags:**
> - `@smoke` — Casos críticos que corren en cada PR
> - `@regression` — Suite completa; corre nightly / pre-release
> - `@critico` — Entra automáticamente al smoke suite
> - `@backend` — Test en plataforma-danos-back o plataforma-core-ohs
> - `@frontend` — Test en cotizador-danos-web
> - `@integracion` — Requiere múltiples capas colaborando

---

## Datos de Prueba Canónicos (Colombia)

```gherkin
# Identificaciones válidas
NIT válido          : "900123456"       (9 dígitos, persona jurídica)
Cédula válida 8d    : "12345678"        (8 dígitos, persona natural)
Cédula válida 10d   : "1023456789"      (10 dígitos, persona natural)
NIT inválido        : "90012345"        (8 dígitos — demasiado corto)
Cédula inválida     : "123456"          (6 dígitos — demasiado corta)
Con guion/espacio   : "900-123 456"     (debe normalizarse a "900123456")

# Códigos Postales colombianos
CP Bogotá válido    : "110111"
CP Cali válido      : "760001"
CP Medellín válido  : "050001"
CP Barranquilla     : "080001"
CP inexistente      : "999999"
CP formato inválido : "065"  (3 dígitos)
CP formato inválido : "06500" (5 dígitos — México)

# Folios de cotización
Folio nuevo         : "COT-000123"
Folio inexistente   : "COT-999999"

# Agentes
Agente activo       : "ag-001" (nombre: "Carlos Rueda")
Agente inexistente  : "ag-999"

# Claves de incendio (giros)
Clave válida        : "REST01"  (nombre: "Restaurante", tasa_base: 0.025)
Clave inválida      : "XXXXX"   (no existe en catálogo)
Clave vacía         : ""        (campo requerido)

# Credenciales de prueba (Firebase — solo entorno local/CI)
Email válido        : "ejecutivo@cotizador.co"   (role: "Ejecutivo de Cuenta")
Email admin         : "admin@cotizador.co"        (role: "Administrador del Sistema")
Email sin rol       : "sinrol@cotizador.co"       (sin custom claim)
Password válido     : "Test1234!"
Token expirado      : "eyJ...expired"

# Tasas y factores
tasa_base válida    : 0.025 (2.5%)
tasa_base inválida  : 1.5   (> 1.0)
factor_tev válido   : 1.15
factor_fhm válido   : 1.25
factor inválido     : 0.95  (< 1.0)

# Vigencias
Vigencia válida     : inicio=2026-05-01, fin=2026-08-01 (92 días)
Vigencia corta      : inicio=2026-05-01, fin=2026-05-10 (9 días — inválido)
Inicio pasado       : 2026-04-10 (anterior a hoy 2026-04-19 — inválido)
```

---

## SPEC-001: Conversiones (Dashboard)

```gherkin
Feature: Navegación y visualización del módulo de Conversiones
  Como Usuario autenticado
  Quiero navegar desde la tarjeta KPI del Dashboard al módulo de Conversiones
  Para analizar métricas de conversión en detalle

  Background:
    Dado que el Usuario está autenticado con token Firebase válido
    Y se encuentra en la página /dashboard

  # ---------------------------------------------------------------------------
  # HU-01: Navegación desde tarjeta KPI
  # ---------------------------------------------------------------------------

  @smoke @frontend @critico
  Scenario: TC-001.01 — Navegación exitosa desde tarjeta Conversiones al módulo
    Dado que el Dashboard muestra las tarjetas KPI (Conversiones, Usuarios Activos, Sesiones Hoy, Ingresos)
    Cuando el usuario hace clic sobre la tarjeta "Conversiones"
    Entonces el sistema navega a /conversiones usando React Router sin recargar la página
    Y la tarjeta mantiene su apariencia visual (valor, tendencia, ícono, color)

  @regression @frontend
  Scenario: TC-001.02 — Acceso sin autenticación redirige a login
    Dado que el usuario NO está autenticado
    Cuando intenta acceder directamente a /conversiones
    Entonces ProtectedRoute redirige al usuario a /login
    Y no se renderizan datos de conversiones

  @regression @frontend
  Scenario: TC-001.03 — Las demás tarjetas KPI no cambian comportamiento
    Dado que la tarjeta Conversiones es clickeable
    Cuando el usuario hace clic en "Usuarios Activos"
    Entonces no hay navegación forzada a /conversiones
    Y el comportamiento de las otras tarjetas se mantiene sin cambios

  # ---------------------------------------------------------------------------
  # HU-02: Módulo de Conversiones completo
  # ---------------------------------------------------------------------------

  @smoke @frontend
  Scenario: TC-001.04 — Módulo de Conversiones carga correctamente
    Dado que el usuario accede a /conversiones
    Cuando la página finaliza la carga
    Entonces se muestra el encabezado con la fecha actual formateada
    Y se muestra el botón "← Volver al Dashboard"
    Y se renderizan exactamente 4 KPIs: Tasa de Conversión, Conversiones Totales, Valor por Conversión, Conversiones Nuevas
    Y se visualiza un gráfico de línea con tendencia de los últimos 30 días
    Y se muestra una tabla con columnas Fecha, Usuario, Tipo de Conversión, Valor y Estado

  @regression @frontend
  Scenario: TC-001.05 — Paginación de conversiones recientes
    Dado que existen más de 10 conversiones recientes
    Cuando el usuario está en /conversiones
    Entonces la tabla muestra máximo 10 registros por página
    Y se muestran controles de paginación funcionales

  @regression @frontend
  Scenario: TC-001.06 — Navegación de regreso al Dashboard
    Dado que el usuario está en /conversiones
    Cuando hace clic en "← Volver al Dashboard"
    Entonces el sistema navega a /dashboard sin recarga
    Y los KPIs del Dashboard conservan su estado
```

---

## SPEC-002: Gestión de Folio de Cotización

```gherkin
Feature: Creación y gestión de folio de cotización de daños
  Como Ejecutivo de Cuenta autenticado
  Quiero iniciar nuevas cotizaciones con folios únicos
  Para comenzar el proceso de cotización de daños

  Background:
    Dado que el Ejecutivo de Cuenta está autenticado con token Firebase válido
    Y se encuentra en /cotizador

  # ---------------------------------------------------------------------------
  # HU-01: Iniciar nueva cotización
  # ---------------------------------------------------------------------------

  @smoke @backend @critico
  Scenario: TC-002.01 — Creación exitosa de folio de cotización
    Dado que el Ejecutivo hace clic en "Nueva Cotización"
    Y se envía el header "Idempotency-Key: uuid-v4-unico"
    Cuando plataforma-danos-back procesa la solicitud POST /api/v1/cotizaciones
    Entonces plataforma-core-ohs retorna un folio secuencial oficial (ej. "COT-000123")
    Y plataforma-danos-back persiste la cotización con estadoCotizacion = "BORRADOR"
    Y la respuesta HTTP es 201 con { numero_folio, estado_cotizacion, version: 1, fecha_creacion }
    Y la SPA navega a /quotes/COT-000123/general-info

  @smoke @frontend
  Scenario: TC-002.02 — Header muestra folio y estado al navegar al flujo
    Dado que la cotización "COT-000123" fue creada exitosamente
    Cuando la SPA navega a /quotes/COT-000123/general-info
    Entonces el header muestra "COT-000123" como folio activo
    Y el header muestra "BORRADOR" como estadoCotizacion

  @regression @backend
  Scenario: TC-002.03 — Fallo al crear folio por indisponibilidad de core-ohs
    Dado que plataforma-core-ohs no responde al solicitar POST /v1/folios
    Cuando plataforma-danos-back intenta obtener un folio
    Entonces plataforma-danos-back responde HTTP 503 con detail descriptivo
    Y no se crea ninguna cotización en la base de datos
    Y la SPA muestra mensaje de error y permanece en /cotizador

  @regression @backend @critico
  Scenario: TC-002.04 — Idempotencia: mismo Idempotency-Key no duplica folio
    Dado que el Ejecutivo ya creó la cotización con "Idempotency-Key: key-abc-123"
    Cuando envía la misma solicitud POST /api/v1/cotizaciones con "Idempotency-Key: key-abc-123"
    Entonces plataforma-danos-back responde HTTP 200 (no 201) con la cotización ya existente
    Y no genera un segundo folio ni registro duplicado en la base de datos

  @regression @backend
  Scenario: TC-002.05 — Solicitud sin Idempotency-Key es rechazada
    Dado que el Ejecutivo envía POST /api/v1/cotizaciones
    Y el header "Idempotency-Key" está ausente
    Cuando plataforma-danos-back valida los headers
    Entonces responde HTTP 400 con detail "Idempotency-Key header requerido"

  @regression @backend
  Scenario: TC-002.06 — Acceso sin token es rechazado
    Dado que una solicitud llega a POST /api/v1/cotizaciones sin header Authorization
    Cuando plataforma-danos-back valida el token
    Entonces responde HTTP 401 Unauthorized

  # ---------------------------------------------------------------------------
  # HU-02: Buscar y recuperar cotización existente
  # ---------------------------------------------------------------------------

  @smoke @backend
  Scenario: TC-002.07 — Búsqueda exitosa por número de folio
    Dado que existe una cotización con numero_folio = "COT-000123" y estadoCotizacion = "EN_PROCESO"
    Cuando el Ejecutivo busca "COT-000123" en /cotizador
    Entonces la lista retorna la cotización con su estadoCotizacion, fechaCreacion y nombre del asegurado
    Y al seleccionarla, navega a /quotes/COT-000123/general-info

  @regression @backend
  Scenario: TC-002.08 — Folio inexistente retorna 404
    Dado que el Ejecutivo ingresa "COT-999999" en el campo de búsqueda
    Cuando plataforma-danos-back evalúa la búsqueda GET /api/v1/cotizaciones/COT-999999
    Entonces responde HTTP 404 con detail "Cotización no encontrada"
    Y la SPA muestra mensaje informativo sin romper el layout

  @regression @frontend
  Scenario: TC-002.09 — Búsqueda sin resultados muestra estado vacío
    Dado que el Ejecutivo busca un término que no coincide con ninguna cotización
    Cuando el sistema evalúa el listado
    Entonces la tabla muestra texto informativo de estado vacío
    Y el botón "Nueva Cotización" permanece visible y habilitado

  @regression @backend
  Scenario: TC-002.10 — Listado paginado de cotizaciones
    Dado que existen 45 cotizaciones del Ejecutivo en base de datos
    Cuando consulta GET /api/v1/cotizaciones?page=1&limit=20
    Entonces retorna 20 cotizaciones y paginación { page:1, limit:20, total:45, total_pages:3 }

  # ---------------------------------------------------------------------------
  # HU-03: Header con folio y estado
  # ---------------------------------------------------------------------------

  @regression @frontend
  Scenario: TC-002.11 — Header sin folio en el dashboard
    Dado que el Ejecutivo está en /cotizador sin cotización activa
    Cuando no hay cotización seleccionada
    Entonces el header no muestra ningún folio ni estado de cotización
    Y muestra únicamente la identidad del usuario autenticado

  @smoke @frontend
  Scenario: TC-002.12 — Header se actualiza al cambiar estado de cotización
    Dado que el Ejecutivo tiene activa la cotización "COT-000123" con estadoCotizacion = "BORRADOR"
    Cuando plataforma-danos-back confirma la actualización y estadoCotizacion cambia a "EN_PROCESO"
    Entonces el header refleja "EN_PROCESO" sin recargar la página completa
```

---

## SPEC-003: Datos Generales del Asegurado

```gherkin
Feature: Captura de datos generales del asegurado colombiano
  Como Ejecutivo de Cuenta autenticado
  Quiero capturar los datos del asegurado con identificación colombiana
  Para completar la sección inicial de la cotización

  Background:
    Dado que el Ejecutivo de Cuenta está autenticado
    Y existe la cotización "COT-000123" con estadoCotizacion = "BORRADOR"
    Y el Ejecutivo se encuentra en /quotes/COT-000123/general-info

  # ---------------------------------------------------------------------------
  # HU-01: Capturar datos del asegurado
  # ---------------------------------------------------------------------------

  @smoke @backend @critico
  Scenario: TC-003.01 — Captura exitosa con NIT válido (persona jurídica)
    Dado que el formulario tiene:
      | nombre_asegurado  | Inversiones Andinas S.A.S.              |
      | tipo_identificacion | NIT                                   |
      | numero_identificacion | 900123456                           |
      | domicilio         | Calle 72 No. 10-34, Bogotá D.C.        |
    Cuando el Ejecutivo hace clic en "Guardar Sección"
    Entonces plataforma-danos-back almacena los datos sin error de validación
    Y responde HTTP 200 con documento actualizado

  @smoke @backend @critico
  Scenario: TC-003.02 — Captura exitosa con Cédula de Ciudadanía válida (persona natural)
    Dado que el formulario tiene:
      | nombre_asegurado  | Juan Carlos Pérez               |
      | tipo_identificacion | CEDULA                        |
      | numero_identificacion | 1023456789                  |
      | domicilio         | Carrera 15 No. 80-25, Bogotá   |
    Cuando el Ejecutivo hace clic en "Guardar Sección"
    Entonces plataforma-danos-back almacena los datos correctamente
    Y responde HTTP 200

  @smoke @backend @critico
  Scenario: TC-003.03 — NIT con menos de 9 dígitos es rechazado
    Dado que el formulario tiene tipo_identificacion = "NIT" y numero_identificacion = "90012345" (8 dígitos)
    Cuando el Ejecutivo intenta guardar la sección
    Entonces plataforma-danos-back responde HTTP 400
    Y el detail contiene "NIT debe tener 9 dígitos"
    Y los datos NO se persisten en base de datos

  @regression @backend
  Scenario: TC-003.04 — Cédula con menos de 8 dígitos es rechazada
    Dado que el formulario tiene tipo_identificacion = "CEDULA" y numero_identificacion = "123456" (6 dígitos)
    Cuando el Ejecutivo intenta guardar la sección
    Entonces plataforma-danos-back responde HTTP 400
    Y el detail contiene "Cédula debe tener entre 8 y 10 dígitos"

  @regression @backend
  Scenario: TC-003.05 — Cédula de Ciudadanía de 8 dígitos es válida
    Dado que tipo_identificacion = "CEDULA" y numero_identificacion = "12345678"
    Cuando se envía el PATCH con datos válidos
    Entonces plataforma-danos-back responde HTTP 200 sin error de validación

  @smoke @frontend @critico
  Scenario: TC-003.06 — Normalización de NIT con guiones y espacios
    Dado que el Ejecutivo pega "900-123 456" en el campo de NIT
    Cuando la SPA procesa el campo antes del envío
    Entonces la SPA normaliza el valor a "900123456" (trim + eliminar no numéricos)
    Y el backend recibe "900123456" (limpio y válido)

  @regression @frontend
  Scenario: TC-003.07 — Normalización de Cédula con espacios
    Dado que el usuario escribe "10 23 456 789" en el campo de Cédula
    Cuando la SPA normaliza antes del envío
    Entonces envía "1023456789" al backend

  # ---------------------------------------------------------------------------
  # HU-02: Seleccionar agente responsable
  # ---------------------------------------------------------------------------

  @smoke @backend
  Scenario: TC-003.08 — Dropdown de agentes carga desde plataforma-core-ohs
    Dado que plataforma-core-ohs tiene agentes activos disponibles
    Cuando el Ejecutivo abre el dropdown de Agente
    Entonces la SPA consulta GET /v1/agents a plataforma-core-ohs
    Y el dropdown muestra lista de agentes con id y nombre
    Y el Ejecutivo puede seleccionar "ag-001 — Carlos Rueda"

  @regression @backend
  Scenario: TC-003.09 — Agente inexistente en catálogo es rechazado
    Dado que el Ejecutivo ingresa agente_id = "ag-999" que no existe en plataforma-core-ohs
    Cuando plataforma-danos-back valida la existencia del agente
    Entonces responde HTTP 400 con detail "Agente no existe en catálogo"
    Y no modifica estado_cotizacion ni version

  @regression @frontend
  Scenario: TC-003.10 — Fallo al cargar catálogo de agentes
    Dado que plataforma-core-ohs no responde al consultar GET /v1/agents
    Cuando la SPA intenta poblar el dropdown
    Entonces muestra mensaje "No se pudo cargar lista de agentes"
    Y deshabilita el campo de Agente temporalmente
    Y muestra un botón de reintento visible

  # ---------------------------------------------------------------------------
  # HU-03: Configurar vigencia de póliza
  # ---------------------------------------------------------------------------

  @smoke @backend
  Scenario: TC-003.11 — Vigencia de 92 días es válida y se calcula automáticamente
    Dado que el Ejecutivo selecciona fecha_inicio = "2026-05-01" y fecha_fin = "2026-08-01"
    Cuando la SPA calcula la diferencia
    Entonces el frontend muestra "Vigencia: 92 días"
    Y no muestra error de validación
    Y el backend acepta las fechas con HTTP 200

  @regression @backend @critico
  Scenario: TC-003.12 — Vigencia menor a 30 días es rechazada
    Dado que el Ejecutivo configura fecha_inicio = "2026-05-01" y fecha_fin = "2026-05-10" (9 días)
    Cuando plataforma-danos-back calcula la diferencia
    Entonces responde HTTP 400 con detail "Vigencia debe ser mínimo 30 días"
    Y la SPA muestra alerta y deshabilita el botón "Guardar"

  @regression @backend @critico
  Scenario: TC-003.13 — Fecha de inicio anterior a hoy es rechazada
    Dado que el Ejecutivo ingresa fecha_inicio = "2026-04-10" (anterior a 2026-04-19)
    Cuando plataforma-danos-back valida las fechas
    Entonces responde HTTP 400 con detail "Fecha de inicio no puede ser anterior a la fecha actual"
    Y no modifica el agregado

  @regression @frontend
  Scenario: TC-003.14 — Selector de fechas deshabilita fechas pasadas en el cliente
    Dado que el Ejecutivo abre el selector de fecha_inicio
    Cuando visualiza el calendario
    Entonces todas las fechas anteriores a la fecha actual (2026-04-19) están deshabilitadas
    Y no pueden ser seleccionadas

  # ---------------------------------------------------------------------------
  # HU-04: Guardar sección y transicionar estado
  # ---------------------------------------------------------------------------

  @smoke @backend @critico
  Scenario: TC-003.15 — Guardado exitoso transiciona BORRADOR → EN_PROCESO
    Dado que todos los campos están completos y validados
    Y la cotización tiene version = 1
    Cuando plataforma-danos-back recibe PATCH /api/v1/cotizaciones/COT-000123/datos-generales con version = 1
    Entonces actualiza datos_asegurado, agente_id y vigencia atómicamente
    Y incrementa version de 1 a 2
    Y transiciona estado_cotizacion de "BORRADOR" a "EN_PROCESO"
    Y responde HTTP 200 con documento actualizado
    Y la SPA muestra "EN_PROCESO" en el header sin recargar la página

  @regression @backend @critico
  Scenario: TC-003.16 — Conflicto de concurrencia optimista (versión desactualizada)
    Dado que la cotización tiene version = 2 en base de datos (modificada por otro usuario)
    Cuando el Ejecutivo A envía PATCH con version = 1
    Entonces plataforma-danos-back responde HTTP 409 Conflict
    Y el detail indica "Versión del documento no coincide. La cotización fue modificada por otro usuario"
    Y la SPA muestra modal con opción "Recargar" para obtener la versión más reciente

  @regression @backend
  Scenario: TC-003.17 — Reintento exitoso tras timeout del servidor
    Dado que plataforma-danos-back devuelve timeout en el primer intento
    Cuando la SPA reintenta con exponential backoff con los mismos datos y version
    Entonces la segunda solicitud es procesada exitosamente
    Y la SPA muestra solo el indicador "Guardando..." sin error al usuario

  Scenario Outline: TC-003.18 — Validación de formatos de identificación colombiana
    Dado que el tipo_identificacion es "<tipo>"
    Y el numero_identificacion es "<numero>"
    Cuando se envía la solicitud PATCH
    Entonces la respuesta es "<resultado>"

    Examples:
      | tipo   | numero     | resultado             |
      | NIT    | 900123456  | HTTP 200 válido       |
      | NIT    | 90012345   | HTTP 400 inválido     |
      | NIT    | 9001234567 | HTTP 400 inválido     |
      | CEDULA | 12345678   | HTTP 200 válido       |
      | CEDULA | 1023456789 | HTTP 200 válido       |
      | CEDULA | 123456     | HTTP 400 inválido     |
      | CEDULA | 12345678901| HTTP 400 inválido     |
```

---

## SPEC-004: Gestión de Ubicaciones y Layout

```gherkin
Feature: Gestión de ubicaciones asegurables en la cotización
  Como Ejecutivo de Cuenta autenticado
  Quiero gestionar ubicaciones con códigos postales colombianos
  Para definir los inmuebles o negocios que serán asegurados

  Background:
    Dado que el Ejecutivo de Cuenta está autenticado
    Y existe la cotización "COT-000123" con estadoCotizacion = "EN_PROCESO"
    Y el Ejecutivo se encuentra en /quotes/COT-000123/locations

  # ---------------------------------------------------------------------------
  # HU-01: Agregar ubicación
  # ---------------------------------------------------------------------------

  @smoke @backend @critico
  Scenario: TC-004.01 — Agregar ubicación con código postal de Bogotá (110111)
    Dado que el Ejecutivo completa:
      | descripcion_ubicacion | Oficina Principal Bogotá |
      | codigo_postal         | 110111                   |
    Cuando hace clic en "Agregar Ubicación"
    Entonces plataforma-danos-back valida CP "110111" contra plataforma-core-ohs
    Y obtiene nivel_zona, colonia y municipio automáticamente
    Y persiste la ubicación en el backend con datos completos
    Y la SPA muestra la ubicación en la grilla con descripción y nivel de riesgo
    Y limpia el formulario para agregar otra ubicación

  @smoke @backend
  Scenario: TC-004.02 — Agregar ubicación con código postal de Cali (760001)
    Dado que el Ejecutivo ingresa codigo_postal = "760001"
    Cuando plataforma-danos-back valida contra plataforma-core-ohs
    Entonces el nivel_zona se resuelve correctamente para Cali
    Y la respuesta HTTP es 201 con ubicación creada incluyendo nivel_zona

  @regression @backend @critico
  Scenario: TC-004.03 — Código postal inexistente en Colombia es rechazado
    Dado que el Ejecutivo ingresa codigo_postal = "999999"
    Cuando hace clic en "Agregar Ubicación"
    Entonces plataforma-core-ohs retorna 404
    Y plataforma-danos-back traduce a HTTP 400 con detail "Código postal inválido"
    Y la SPA muestra error en línea sin cerrar el formulario
    Y no se crea ninguna ubicación en la base de datos

  @regression @backend
  Scenario: TC-004.04 — Indisponibilidad de core-ohs al resolver nivel_zona
    Dado que plataforma-core-ohs no responde al consultar el CP
    Cuando plataforma-danos-back intenta resolver el nivel_zona
    Entonces plataforma-danos-back responde HTTP 503
    Y la SPA muestra mensaje de indisponibilidad temporal
    Y la ubicación NO se persiste (sin nivel_zona resuelto)

  @regression @frontend
  Scenario: TC-004.05 — Descripción excede 255 caracteres es rechazada en cliente
    Dado que el Ejecutivo intenta ingresar una descripción de 256 caracteres
    Cuando hace clic en "Agregar Ubicación"
    Entonces la SPA valida en cliente y muestra error "máximo 255 caracteres"
    Y el envío al backend está bloqueado

  # ---------------------------------------------------------------------------
  # HU-02: Validar código postal colombiano
  # ---------------------------------------------------------------------------

  @smoke @backend @critico
  Scenario: TC-004.06 — Código postal de 5 dígitos (formato México) es rechazado en cliente
    Dado que el Ejecutivo ingresa codigo_postal = "06500" (5 dígitos — formato incorrecto para Colombia)
    Cuando la SPA valida el campo
    Entonces muestra error "Código postal debe tener 6 dígitos"
    Y no realiza consulta a plataforma-core-ohs

  @regression @frontend
  Scenario: TC-004.07 — Código postal con 3 dígitos es rechazado en cliente
    Dado que el Ejecutivo ingresa codigo_postal = "065"
    Cuando la SPA valida el campo
    Entonces muestra error de validación de formato (6 dígitos obligatorios)
    Y no se realiza ninguna consulta de red

  @smoke @backend
  Scenario: TC-004.08 — CP válido retorna nivel_zona, colonia, municipio y estado
    Dado que el CP "110111" existe en plataforma-core-ohs
    Cuando plataforma-danos-back consulta GET /v1/zip-codes/110111
    Entonces plataforma-core-ohs retorna HTTP 200 con:
      | codigo_postal | 110111       |
      | nivel_zona    | CAT          |
      | colonia       | La Candelaria|
      | municipio     | Bogotá D.C.  |
      | estado        | Cundinamarca |

  Scenario Outline: TC-004.09 — Variantes de validación de CP colombiano
    Dado que el Ejecutivo ingresa codigo_postal = "<cp>"
    Cuando la SPA o el backend valida el campo
    Entonces el resultado es "<resultado>"

    Examples:
      | cp      | resultado                                |
      | 110111  | válido — acepta (Bogotá)                 |
      | 760001  | válido — acepta (Cali)                   |
      | 050001  | válido — acepta (Medellín)               |
      | 999999  | inválido — 404 core-ohs                  |
      | 065     | inválido — formato (3 dígitos)           |
      | 06500   | inválido — formato (5 dígitos)           |
      | 1101119 | inválido — formato (7 dígitos)           |
      | ABC123  | inválido — no numérico                   |

  # ---------------------------------------------------------------------------
  # HU-03: Editar ubicación existente
  # ---------------------------------------------------------------------------

  @regression @backend
  Scenario: TC-004.10 — Editar código postal revalida contra core-ohs
    Dado que existe una ubicación con codigo_postal = "110111"
    Cuando el Ejecutivo edita el codigo_postal a "760001" y hace clic en "Guardar Cambios"
    Entonces el sistema consulta GET /v1/zip-codes/760001 en plataforma-core-ohs
    Y actualiza nivel_zona con el nuevo valor
    Y persiste la ubicación con version incrementada (optimistic locking)
    Y la grilla refleja los cambios al instante

  @regression @backend @critico
  Scenario: TC-004.11 — Conflicto de versión en edición concurrente
    Dado que la ubicación fue editada por otro usuario y el version en BD aumentó
    Cuando el Ejecutivo A envía PUT con version desactualizada
    Entonces plataforma-danos-back responde HTTP 409 Conflict
    Y la SPA muestra alerta "La ubicación fue modificada por otro usuario. Recargando..."
    Y recarga los datos desde el servidor sin perder otros cambios

  @regression @backend
  Scenario: TC-004.12 — Nuevo código postal inválido en edición mantiene estado anterior
    Dado que se intenta cambiar codigo_postal a "999999" (inexistente)
    Cuando el sistema valida contra plataforma-core-ohs
    Entonces plataforma-danos-back responde HTTP 400
    Y la ubicación mantiene su estado anterior sin actualizarse
    Y la SPA muestra error descriptivo sin cerrar el editor

  @regression @backend
  Scenario: TC-004.13 — Editar solo descripción no consulta core-ohs
    Dado que se edita solo la descripcion_ubicacion manteniendo el mismo codigo_postal
    Cuando hace clic en "Guardar Cambios"
    Entonces no se realiza consulta a plataforma-core-ohs (sin cambio de CP)
    Y la actualización es inmediata (solo cambio de descripción)

  # ---------------------------------------------------------------------------
  # HU-04: Eliminar ubicación
  # ---------------------------------------------------------------------------

  @regression @backend
  Scenario: TC-004.14 — Eliminación exitosa de ubicación cuando hay múltiples
    Dado que la cotización tiene 3 ubicaciones válidas
    Cuando el Ejecutivo selecciona una ubicación y hace clic en "Eliminar"
    Y confirma la acción en el diálogo de confirmación
    Entonces plataforma-danos-back elimina la ubicación
    Y version del agregado se incrementa
    Y la SPA remueve la ubicación de la grilla inmediatamente

  @regression @backend @critico
  Scenario: TC-004.15 — No se puede eliminar última ubicación si cotización está EN_PROCESO
    Dado que la cotización tiene exactamente 1 ubicación y estadoCotizacion = "EN_PROCESO"
    Cuando el Ejecutivo intenta eliminar esa única ubicación
    Entonces plataforma-danos-back responde HTTP 422 Unprocessable Entity
    Y la SPA muestra alerta "No se puede eliminar la última ubicación en cotizaciones en proceso"
    Y el botón "Eliminar" permanece deshabilitado en la UI

  @regression @backend
  Scenario: TC-004.16 — Sí se puede eliminar única ubicación si cotización está en BORRADOR
    Dado que la cotización tiene 1 ubicación y estadoCotizacion = "BORRADOR"
    Cuando el Ejecutivo elimina la única ubicación
    Entonces la eliminación se permite sin restricción
    Y el botón "Calcular" se deshabilita (sin ubicaciones válidas)

  # ---------------------------------------------------------------------------
  # HU-05: Alertas de ubicaciones incompletas
  # ---------------------------------------------------------------------------

  @smoke @frontend
  Scenario: TC-004.17 — Badge de alerta naranja en ubicación incompleta
    Dado que existe una ubicación sin codigo_postal válido
    Cuando el Ejecutivo visualiza el layout
    Entonces la ubicación muestra badge/ícono visual de "Incompleta"
    Y el color del indicador es naranja (warning, no rojo)
    Y no bloquea agregar, editar o eliminar otras ubicaciones

  @smoke @frontend @critico
  Scenario: TC-004.18 — Botón Calcular deshabilitado sin ubicaciones válidas
    Dado que ninguna ubicación está marcada como completada
    Cuando el Ejecutivo visualiza el layout
    Entonces el botón "Calcular" está deshabilitado (disabled)
    Y un tooltip muestra "Completa al menos una ubicación para calcular"

  @regression @frontend
  Scenario: TC-004.19 — Alerta desaparece al completar ubicación
    Dado que una ubicación muestra alerta de incompleta por falta de codigo_postal
    Cuando el Ejecutivo agrega un codigo_postal válido y guarda
    Y el nivel_zona se resuelve exitosamente
    Entonces la alerta de "Incompleta" desaparece
    Y aparece el badge "Completa" en la ubicación

  # ---------------------------------------------------------------------------
  # HU-06: Capturar giro comercial de la ubicación
  # ---------------------------------------------------------------------------

  @smoke @backend @critico
  Scenario: TC-004.20 — Guardar ubicación con giro válido
    Dado que el Ejecutivo ingresa giro.nombre = "Restaurante" y giro.clave_incendio = "REST01"
    Y "REST01" existe en el catálogo de plataforma-core-ohs
    Cuando hace clic en "Guardar Ubicación"
    Entonces plataforma-danos-back persiste la ubicación con el giro completo
    Y retorna HTTP 201 con el agregado actualizado incluyendo giro.clave_incendio = "REST01"

  @regression @backend @critico
  Scenario: TC-004.21 — clave_incendio se propaga al configurar coberturas
    Dado que la ubicación tiene giro.clave_incendio = "REST01"
    Cuando el Ejecutivo accede a configurar coberturas de esa ubicación
    Entonces plataforma-danos-back usa "REST01" para consultar la tasa base en core-ohs
    Y la cobertura de Incendio se inicializa con tasa_base del catálogo

  @regression @backend @critico
  Scenario: TC-004.22 — Guardar ubicación con clave_incendio vacía retorna 400
    Dado que el Ejecutivo deja giro.clave_incendio en blanco
    Cuando intenta guardar la ubicación
    Entonces plataforma-danos-back responde HTTP 400 Bad Request
    Y el mensaje indica "clave_incendio es requerida"
    Y la SPA muestra el error inline en el campo

  @smoke @backend @critico
  Scenario: TC-004.23 — Calcular con clave_incendio inexistente en catálogo retorna 422
    Dado que la ubicación fue guardada con giro.clave_incendio = "XXXXX"
    Y "XXXXX" no existe en el catálogo de plataforma-core-ohs
    Cuando plataforma-danos-back intenta calcular la prima
    Entonces responde HTTP 422 Unprocessable Entity
    Y el mensaje indica "clave_incendio 'XXXXX' no encontrada en catálogo"
    Y estadoCotizacion no transiciona (permanece sin calcular)

  @regression @backend
  Scenario: TC-004.24 — Editar giro sin cambiar CP no re-consulta zip-codes
    Dado que el Ejecutivo edita solo giro.nombre de "Restaurante" a "Cafetería" sin cambiar codigo_postal
    Cuando hace clic en "Guardar Cambios"
    Entonces plataforma-danos-back NO consulta GET /v1/zip-codes/{cp} (sin cambio de CP)
    Y sí consulta GET /v1/tariffs/fire/{clave} si clave_incendio también cambió
    Y la ubicación se actualiza con version incrementada
```

---

## SPEC-005: Coberturas y Garantías

```gherkin
Feature: Selección de coberturas y garantías por ubicación
  Como Ejecutivo de Cuenta autenticado
  Quiero configurar coberturas y garantías para cada ubicación
  Para definir exactamente qué riesgos serán asegurados

  Background:
    Dado que el Ejecutivo de Cuenta está autenticado
    Y existe la cotización "COT-000123" con al menos una ubicacion_completa
    Y el Ejecutivo se encuentra en /quotes/COT-000123/technical-info

  # ---------------------------------------------------------------------------
  # HU-01: Seleccionar coberturas
  # ---------------------------------------------------------------------------

  @smoke @backend @critico
  Scenario: TC-005.01 — Catálogo de coberturas carga desde core-ohs
    Dado que plataforma-core-ohs tiene coberturas disponibles
    Cuando se renderiza la pantalla technical-info para la primera ubicación
    Entonces el sistema consulta GET /v1/coverages a plataforma-core-ohs
    Y muestra checkboxlist con coberturas disponibles (Incendio, Equipo Electrónico, Responsabilidad Civil, etc.)
    Y la cobertura de Incendio está pre-seleccionada y marcada como obligatoria

  @regression @backend
  Scenario: TC-005.02 — Fallo al cargar catálogo de coberturas
    Dado que plataforma-core-ohs no responde al consultar GET /v1/coverages
    Cuando la SPA intenta cargar la pantalla
    Entonces la SPA muestra mensaje de error con opción de reintentar
    Y la pantalla no queda bloqueada (usuario puede navegar atrás)

  @smoke @frontend @critico
  Scenario: TC-005.03 — Incendio no puede ser deseleccionada
    Dado que la cobertura de Incendio está pre-seleccionada
    Cuando el Ejecutivo hace clic en el checkbox de Incendio para desmarcarlo
    Entonces la UI impide la deselección
    Y un tooltip muestra "Incendio es obligatoria"
    Y el checkbox permanece marcado

  # ---------------------------------------------------------------------------
  # HU-02: Consultar tasa base de incendio
  # ---------------------------------------------------------------------------

  @smoke @backend @critico
  Scenario: TC-005.04 — Consulta exitosa de tasa base por clave de giro
    Dado que la cotización tiene clave_incendio = "4742"
    Cuando plataforma-danos-back procesa la solicitud de guardar coberturas con Incendio seleccionada
    Entonces consulta GET /v1/tariffs/fire?clave_incendio=4742 a plataforma-core-ohs
    Y recibe tasa_base_incendio = 0.025 (2.5%)
    Y almacena el valor en cotizacion.coberturas_por_ubicacion[].cobertura_incendio.tasa_base
    Y responde HTTP 200 con datos completos

  @regression @backend @critico
  Scenario: TC-005.05 — Clave de incendio inválida rechaza la cobertura
    Dado que la clave_incendio = "9999" no existe en plataforma-core-ohs
    Cuando plataforma-danos-back consulta GET /v1/tariffs/fire?clave_incendio=9999
    Entonces plataforma-core-ohs responde HTTP 404
    Y plataforma-danos-back retorna HTTP 422 con detail "Clave de incendio no válida para este giro"
    Y no persiste la cobertura de Incendio sin tasa_base válida

  @regression @backend @frontend
  Scenario: TC-005.06 — Timeout en core-ohs habilita entrada manual de tasa
    Dado que plataforma-core-ohs no responde en 5 segundos
    Cuando plataforma-danos-back no puede obtener la tasa base
    Entonces plataforma-danos-back retorna HTTP 200 con tasa_base_incendio = null
    Y la SPA muestra un input manual para ingresar la tasa manualmente
    Y valida que sea número decimal entre 0 y 100
    Y muestra advertencia amarilla "Consulta de tarifa automática no disponible; ingrese tasa manualmente"

  # ---------------------------------------------------------------------------
  # HU-03: Configurar suma asegurada y deducible
  # ---------------------------------------------------------------------------

  @smoke @backend
  Scenario: TC-005.07 — Suma asegurada y deducible válidos aceptados
    Dado que el Ejecutivo selecciona la cobertura de Equipo Electrónico
    Cuando ingresa suma_asegurada = 500000 y deducible = 5% (porcentaje)
    Entonces la validación acepta ambos valores
    Y habilita el siguiente campo (garantías)
    Y muestra confirmación "Suma asegurada: $500,000 | Deducible: 5%"

  @regression @backend @critico
  Scenario: TC-005.08 — Suma asegurada en cero o negativa es rechazada
    Dado que el Ejecutivo intenta ingresar suma_asegurada = 0
    Cuando intenta guardar la cobertura
    Entonces la validación rechaza con error "Suma asegurada debe ser mayor a $0"
    Y el campo se resalta en rojo
    Y no permite avanzar sin corregir

  @regression @backend
  Scenario: TC-005.09 — Deducible porcentual mayor a 100% es rechazado
    Dado que el Ejecutivo ingresa deducible = 150%
    Cuando intenta guardar
    Entonces la validación rechaza con error "Deducible porcentual no puede exceder 100%"

  Scenario Outline: TC-005.10 — Variantes de suma asegurada
    Dado que el Ejecutivo ingresa suma_asegurada = <valor>
    Cuando intenta guardar la cobertura
    Entonces la respuesta es "<resultado>"

    Examples:
      | valor    | resultado                              |
      | 500000   | aceptado (válido)                      |
      | 1        | aceptado (mínimo válido > 0)           |
      | 0        | rechazado (debe ser > $0)              |
      | -100000  | rechazado (negativo inválido)          |
      | 999999999| aceptado (monto muy alto, sin límite)  |

  # ---------------------------------------------------------------------------
  # HU-04: Garantías técnicas
  # ---------------------------------------------------------------------------

  @regression @backend
  Scenario: TC-005.11 — Seleccionar garantías de cobertura Equipo Electrónico
    Dado que el Ejecutivo selecciona la cobertura de Equipo Electrónico
    Cuando accede a la sección de garantías
    Entonces muestra checkboxlist con: Portátiles, Tablets, Cámaras, Otros periféricos
    Y permite seleccionar múltiples garantías
    Y persiste las garantías seleccionadas asociadas a la cobertura y ubicación

  @regression @backend
  Scenario: TC-005.12 — Cobertura sin garantías disponibles muestra mensaje informativo
    Dado que una cobertura no tiene garantías disponibles en plataforma-core-ohs
    Cuando el Ejecutivo navega a garantías de esa cobertura
    Entonces muestra "No hay garantías disponibles para esta cobertura"
    Y el usuario puede continuar sin seleccionar garantías

  @regression @backend
  Scenario: TC-005.13 — Cambiar garantías después de guardar actualiza documento
    Dado que el usuario ya guardó con garantía "Portátiles" seleccionada
    Cuando abre la sección y deselecciona "Portátiles"
    Entonces el documento se actualiza y la version se incrementa
    Y muestra confirmación "Garantías actualizadas exitosamente"

  # ---------------------------------------------------------------------------
  # HU-05: Guardar coberturas con optimistic locking
  # ---------------------------------------------------------------------------

  @smoke @backend @critico
  Scenario: TC-005.14 — Guardar coberturas exitosamente con version correcta
    Dado que el documento tiene version = 2
    Cuando el Ejecutivo envía PATCH .../coberturas con version = 2
    Entonces plataforma-danos-back persiste la configuración
    Y retorna HTTP 200 con agregado actualizado y version = 3
    Y la SPA muestra toast "Coberturas guardadas"
    Y la version local se actualiza a 3

  @regression @backend @critico
  Scenario: TC-005.15 — Conflicto de versión en coberturas retorna 409
    Dado que el documento tiene version = 4 en BD
    Cuando el cliente envía PATCH con version = 3
    Entonces plataforma-danos-back responde HTTP 409
    Y el detail dice "La cotización fue modificada por otro usuario. Por favor, recargue."
    Y la SPA muestra modal con opciones: Recargar | Descartar cambios

  @regression @backend @critico
  Scenario: TC-005.16 — Avanzar sin Incendio configurado en alguna ubicación es bloqueado
    Dado que la cotización tiene 2 ubicaciones, pero la segunda no tiene cobertura Incendio
    Cuando el Ejecutivo intenta avanzar al cálculo
    Entonces la validación rechaza con "Cada ubicación debe tener al menos la cobertura de Incendio"
    Y resalta la ubicación problemática en la lista
    Y requiere que el usuario regrese y agregue Incendio
```

---

## SPEC-006: Cálculo de Prima Neta y Prima Comercial

```gherkin
Feature: Cálculo actuarial de prima neta y prima comercial
  Como Ejecutivo de Cuenta autenticado
  Quiero calcular la prima de la cotización
  Para obtener el costo total del seguro a presentar al asegurado

  Background:
    Dado que el Ejecutivo de Cuenta está autenticado
    Y existe la cotización "COT-000123" con estadoCotizacion = "EN_PROCESO"
    Y la cotización tiene al menos una ubicacion_completa con cobertura de Incendio con suma_asegurada > 0
    Y el Ejecutivo se encuentra en /quotes/COT-000123/terms-and-conditions

  # ---------------------------------------------------------------------------
  # HU-01: Ejecutar cálculo de prima
  # ---------------------------------------------------------------------------

  @smoke @backend @critico
  Scenario: TC-006.01 — Cálculo exitoso transiciona cotización a CALCULADA
    Dado que todas las condiciones mínimas se cumplen
    Cuando el Ejecutivo hace clic en el botón "Calcular"
    Entonces plataforma-danos-back consulta tasas y factores en plataforma-core-ohs
    Y aplica las reglas actuariales por cobertura y ubicación
    Y persiste el resultado en la sección finanzas del agregado
    Y estadoCotizacion transiciona a "CALCULADA"
    Y la SPA muestra el resumen financiero con prima_neta, prima_comercial y desglose por ubicación

  @regression @backend @critico
  Scenario: TC-006.02 — Fallo de cálculo por indisponibilidad de core-ohs mantiene estado
    Dado que plataforma-core-ohs no responde al obtener factores actuariales
    Cuando el Ejecutivo hace clic en "Calcular"
    Entonces plataforma-danos-back responde HTTP 503 con detail descriptivo
    Y estadoCotizacion permanece en "EN_PROCESO" (no transiciona a CALCULADA)
    Y la SPA muestra mensaje de error y mantiene el botón "Calcular" habilitado para reintentar

  @smoke @frontend @critico
  Scenario: TC-006.03 — Botón Calcular deshabilitado sin condiciones mínimas
    Dado que la cotización no tiene ninguna ubicacion_completa con coberturas válidas
    Cuando el Ejecutivo visualiza la pantalla terms-and-conditions
    Entonces el botón "Calcular" está deshabilitado
    Y se muestra un mensaje informativo indicando las condiciones requeridas

  # ---------------------------------------------------------------------------
  # HU-02: Factores de zona catastrófica
  # ---------------------------------------------------------------------------

  @smoke @backend @critico
  Scenario: TC-006.04 — Consulta exitosa de factor TEV/FHM por nivel_zona
    Dado que la cotización tiene una ubicación con nivel_zona = "ZONA_2"
    Cuando plataforma-danos-back inicia el cálculo
    Entonces consulta GET /v1/zone-factors/ZONA_2 en plataforma-core-ohs
    Y recibe factor_tev = 1.15 y factor_fhm = 1.25
    Y aplica el factor correspondiente en el cálculo de prima de esa ubicación

  @regression @backend @critico
  Scenario: TC-006.05 — nivel_zona no encontrado aborta cálculo completo
    Dado que una ubicación tiene nivel_zona que no existe en core-ohs
    Cuando plataforma-danos-back solicita los factores
    Entonces plataforma-core-ohs responde HTTP 404
    Y plataforma-danos-back responde HTTP 422 indicando la ubicación con nivel_zona inválido
    Y no actualiza la sección finanzas (cálculo atómico)

  @regression @backend
  Scenario: TC-006.06 — Deduplicación de consultas por nivel_zona
    Dado que la cotización tiene 3 ubicaciones con el mismo nivel_zona = "ZONA_1"
    Cuando plataforma-danos-back orquesta el cálculo
    Entonces consulta plataforma-core-ohs exactamente una vez por nivel_zona único
    Y reutiliza el factor para todas las ubicaciones del mismo nivel

  # ---------------------------------------------------------------------------
  # HU-03: Visualizar resumen financiero
  # ---------------------------------------------------------------------------

  @smoke @frontend @critico
  Scenario: TC-006.07 — Resumen financiero completo se muestra tras cálculo exitoso
    Dado que estadoCotizacion = "CALCULADA" con finanzas calculadas
    Cuando la página finaliza la carga
    Entonces se muestra prima_neta_total, prima_comercial_total y recargo_comercial aplicado
    Y se muestra desglose por ubicación con prima parcial de cada una
    Y se muestra desglose por cobertura dentro de cada ubicación con valor calculado

  @regression @frontend
  Scenario: TC-006.08 — Error al cargar resumen financiero muestra opción de reintento
    Dado que el backend no responde al consultar finanzas
    Cuando falla la carga del resumen
    Entonces la SPA muestra mensaje de error con opción de reintentar
    Y no rompe el layout ni el flujo de navegación

  @regression @frontend @critico
  Scenario: TC-006.09 — Advertencia de resumen desactualizado tras modificación
    Dado que la cotización tiene estadoCotizacion = "CALCULADA" con un cálculo previo
    Y el Ejecutivo modificó una ubicación o cobertura después del cálculo
    Cuando visualiza la pantalla terms-and-conditions
    Entonces la SPA muestra advertencia "El resumen puede estar desactualizado"
    Y el botón "Calcular" vuelve a habilitarse para recalcular

  # ---------------------------------------------------------------------------
  # HU-04: Recálculo de cotización
  # ---------------------------------------------------------------------------

  @regression @backend @critico
  Scenario: TC-006.10 — Recálculo exitoso sobrescribe finanzas anteriores
    Dado que estadoCotizacion = "CALCULADA" y el Ejecutivo modificó coberturas
    Cuando hace clic en "Calcular" nuevamente
    Entonces plataforma-danos-back ejecuta cálculo completo con datos actualizados
    Y sobrescribe la sección finanzas con los nuevos valores
    Y estadoCotizacion permanece en "CALCULADA"
    Y fecha_ultima_actualizacion y version del agregado se actualizan

  @regression @backend
  Scenario: TC-006.11 — Recálculo con conflicto de versión retorna 409
    Dado que dos sesiones intentan recalcular simultáneamente la misma cotización
    Cuando la segunda solicitud llega con version desactualizada
    Entonces plataforma-danos-back responde HTTP 409
    Y la SPA muestra modal de conflicto con opción de recargar

  @regression @backend
  Scenario: TC-006.12 — Suma asegurada cero en alguna ubicación aborta cálculo
    Dado que una ubicación tiene suma_asegurada = 0 en todas sus coberturas
    Cuando plataforma-danos-back valida antes del cálculo
    Entonces responde HTTP 422 indicando la ubicación inválida
    Y no ejecuta el cálculo parcial ni actualiza finanzas

  Scenario Outline: TC-006.13 — Verificar fórmula prima neta por cobertura
    Dado que la cobertura tiene tasa_base = <tasa> y factor_zona = <factor> y suma_asegurada = <suma>
    Cuando plataforma-danos-back ejecuta el cálculo
    Entonces la prima_neta de esa cobertura es <prima_neta_esperada>

    Examples:
      | tasa  | factor | suma      | prima_neta_esperada |
      | 0.025 | 1.15   | 1000000   | 28750.0             |
      | 0.030 | 1.25   | 500000    | 18750.0             |
      | 0.020 | 1.10   | 2000000   | 44000.0             |
```

---

## SPEC-007: Catálogo de Referencia — Plataforma Core OHS

```gherkin
Feature: Administración del catálogo maestro en plataforma-core-ohs
  Como Administrador del Sistema
  Quiero gestionar agentes, códigos postales, tarifas y factores de zona
  Para mantener el catálogo centralizado y actualizado

  Background:
    Dado que el sistema tiene la base de datos de plataforma-core-ohs disponible

  # ---------------------------------------------------------------------------
  # HU-01: Consultar catálogo de agentes
  # ---------------------------------------------------------------------------

  @smoke @backend @critico
  Scenario: TC-007.01 — Listar agentes activos con paginación
    Dado que existen 25 agentes activos en la base de datos
    Cuando un usuario autenticado consulta GET /v1/agents?page=1&limit=20
    Entonces retorna HTTP 200 con 20 agentes en el array de resultados
    Y la paginación indica total_count = 25

  @regression @backend
  Scenario: TC-007.02 — Consulta sin token retorna 401
    Dado que la solicitud llega a GET /v1/agents sin header Authorization
    Cuando plataforma-core-ohs valida el token
    Entonces retorna HTTP 401 con mensaje "Token inválido o expirado"

  @regression @backend
  Scenario: TC-007.03 — Sin agentes activos retorna lista vacía
    Dado que todos los agentes están desactivados (activo = false)
    Cuando un usuario autenticado consulta GET /v1/agents
    Entonces retorna HTTP 200 con array vacío y total_count = 0

  # ---------------------------------------------------------------------------
  # HU-02: Administrar agentes (CRUD)
  # ---------------------------------------------------------------------------

  @smoke @backend @critico
  Scenario: TC-007.04 — Crear agente con datos válidos
    Dado que un Administrador del Sistema está autenticado
    Cuando envía POST /v1/agents con { nombre: "Ana García", email: "ana@seguros.co", telefono: "3101234567" }
    Entonces retorna HTTP 201 Created con agent_id, nombre, activo = true, created_at, updated_at

  @regression @backend
  Scenario: TC-007.05 — Actualizar datos de agente existente
    Dado que existe el agente "ag-001"
    Cuando un Administrador envía PUT /v1/agents/ag-001 con email actualizado
    Entonces retorna HTTP 200 con agente actualizado e updated_at incrementado

  @regression @backend
  Scenario: TC-007.06 — Desactivar agente (soft delete)
    Dado que existe el agente activo "ag-001"
    Cuando un Administrador envía DELETE /v1/agents/ag-001
    Entonces retorna HTTP 204 No Content
    Y el agente queda con activo = false en la base de datos
    Y el registro no se elimina físicamente

  @smoke @backend @critico
  Scenario: TC-007.07 — Ejecutivo de Cuenta no puede crear agente
    Dado que un Ejecutivo de Cuenta (rol no Administrador) intenta crear un agente
    Cuando envía POST /v1/agents con datos válidos
    Entonces retorna HTTP 403 Forbidden con "Permiso denegado: solo Administrador"

  @regression @backend
  Scenario: TC-007.08 — Email duplicado en agentes retorna 409
    Dado que ya existe un agente con email "vendedor@seguros.co"
    Cuando se intenta crear otro agente con el mismo email
    Entonces retorna HTTP 409 Conflict con "Email ya registrado"

  @regression @backend
  Scenario: TC-007.09 — Actualización de agente inexistente retorna 404
    Dado que el agente "ag-999" no existe
    Cuando un Administrador envía PUT /v1/agents/ag-999
    Entonces retorna HTTP 404 Not Found con "Agente no encontrado"

  @regression @backend
  Scenario: TC-007.10 — Desactivar agente ya desactivado es idempotente
    Dado que el agente "ag-001" ya tiene activo = false
    Cuando un Administrador envía DELETE /v1/agents/ag-001 nuevamente
    Entonces retorna HTTP 204 No Content sin error (operación idempotente)

  # ---------------------------------------------------------------------------
  # HU-03: Códigos postales colombianos
  # ---------------------------------------------------------------------------

  @smoke @backend @critico
  Scenario: TC-007.11 — Consultar CP colombiano válido retorna datos geográficos
    Dado que el CP "110111" existe con nivel_zona = "CAT", municipio = "Bogotá D.C.", estado = "Cundinamarca"
    Cuando consulta GET /v1/zip-codes/110111
    Entonces retorna HTTP 200 con { codigo_postal, nivel_zona, colonia, municipio, estado }

  @regression @backend @critico
  Scenario: TC-007.12 — CP con menos de 6 dígitos retorna 400
    Dado que se intenta consultar con CP = "065" (3 dígitos)
    Cuando envía GET /v1/zip-codes/065
    Entonces retorna HTTP 400 Bad Request con "Código postal debe tener 6 dígitos"

  @regression @backend
  Scenario: TC-007.13 — CP inexistente retorna 404
    Dado que el CP "999999" nunca fue cargado en el catálogo
    Cuando consulta GET /v1/zip-codes/999999
    Entonces retorna HTTP 404 Not Found con "Código postal no encontrado"

  @regression @backend
  Scenario: TC-007.14 — CP con datos geográficos parciales (colonia null) retorna 200
    Dado que el CP "050001" existe pero sin colonia asignada
    Cuando consulta GET /v1/zip-codes/050001
    Entonces retorna HTTP 200 con colonia = null y los demás campos completos

  Scenario Outline: TC-007.15 — Variantes de validación de CP en core-ohs
    Dado que se consulta GET /v1/zip-codes/<cp>
    Entonces la respuesta HTTP es <status>

    Examples:
      | cp      | status |
      | 110111  | 200    |
      | 760001  | 200    |
      | 050001  | 200    |
      | 999999  | 404    |
      | 065     | 400    |
      | 06500   | 400    |

  # ---------------------------------------------------------------------------
  # HU-04 y HU-05: Tarifas base de incendio
  # ---------------------------------------------------------------------------

  @smoke @backend @critico
  Scenario: TC-007.16 — Crear nueva tarifa de incendio (upsert — clave inexistente)
    Dado que la clave "0111" no existe en el catálogo de tarifas
    Cuando un Administrador envía PUT /v1/tariffs/fire/0111 con { tasa_base: 0.025 }
    Entonces retorna HTTP 200 con { clave_incendio: "0111", tasa_base: 0.025, created_at, updated_at }

  @regression @backend
  Scenario: TC-007.17 — Actualizar tarifa existente
    Dado que existe la clave "0111" con tasa_base = 0.025
    Cuando un Administrador envía PUT /v1/tariffs/fire/0111 con { tasa_base: 0.035 }
    Entonces retorna HTTP 200 con tasa_base = 0.035 e updated_at actualizado

  @regression @backend @critico
  Scenario: TC-007.18 — tasa_base negativa o mayor a 1.0 es rechazada
    Dado que se intenta crear tarifa con tasa_base = 1.5
    Cuando envía PUT /v1/tariffs/fire/0111
    Entonces retorna HTTP 400 con "tasa_base debe estar entre 0 y 1"

  @regression @backend
  Scenario: TC-007.19 — Ejecutivo de Cuenta no puede actualizar tarifas
    Dado que un Ejecutivo de Cuenta (no Administrador) intenta actualizar una tarifa
    Cuando envía PUT /v1/tariffs/fire/0111
    Entonces retorna HTTP 403 Forbidden con "Permiso denegado"

  @regression @backend
  Scenario: TC-007.20 — clave_incendio con formato inválido (no 4 dígitos)
    Dado que se intenta crear tarifa con clave_incendio = "ABC"
    Cuando envía PUT /v1/tariffs/fire/ABC
    Entonces retorna HTTP 400 con "clave_incendio debe ser 4 dígitos"

  @smoke @backend @critico
  Scenario: TC-007.21 — Consultar tasa base de clave existente
    Dado que existe la clave "0111" con tasa_base = 0.025
    Cuando consulta GET /v1/tariffs/fire?clave_incendio=0111
    Entonces retorna HTTP 200 con [{ clave_incendio, tasa_base, created_at, updated_at }]

  @regression @backend
  Scenario: TC-007.22 — Consultar clave inexistente retorna 404
    Dado que la clave "9999" no existe
    Cuando consulta GET /v1/tariffs/fire?clave_incendio=9999
    Entonces retorna HTTP 404 con "Tarifa no encontrada"

  @regression @backend
  Scenario: TC-007.23 — Listar todas las tarifas sin filtro (paginado)
    Dado que existen 50 claves de giro en el catálogo
    Cuando consulta GET /v1/tariffs/fire sin parámetros
    Entonces retorna HTTP 200 con resultados paginados (máximo 100 por página)

  Scenario Outline: TC-007.24 — Variantes de validación de tasa_base
    Dado que se intenta crear tarifa con tasa_base = <valor>
    Cuando envía PUT /v1/tariffs/fire/0111
    Entonces la respuesta es "<resultado>"

    Examples:
      | valor | resultado           |
      | 0.025 | HTTP 200 válido     |
      | 0.0   | HTTP 200 válido     |
      | 1.0   | HTTP 200 válido     |
      | 1.001 | HTTP 400 inválido   |
      | -0.01 | HTTP 400 inválido   |
      | 1.5   | HTTP 400 inválido   |

  # ---------------------------------------------------------------------------
  # HU-06: Factores de zona catastrófica (TEV/FHM)
  # ---------------------------------------------------------------------------

  @smoke @backend @critico
  Scenario: TC-007.25 — Crear factores de zona catastrófica (upsert)
    Dado que el nivel_zona = "ZONA_2" no tiene factores asignados
    Cuando un Administrador envía PUT /v1/zone-factors/ZONA_2 con { factor_tev: 1.15, factor_fhm: 1.25 }
    Entonces retorna HTTP 200 con { nivel_zona: "ZONA_2", factor_tev: 1.15, factor_fhm: 1.25, updated_at }

  @regression @backend
  Scenario: TC-007.26 — Consultar factores de zona existente
    Dado que existen factores para nivel_zona = "ZONA_1"
    Cuando consulta GET /v1/zone-factors/ZONA_1
    Entonces retorna HTTP 200 con factor_tev y factor_fhm

  @regression @backend @critico
  Scenario: TC-007.27 — Factores menores a 1.0 son rechazados
    Dado que se intenta crear factor_tev = 0.95 (inválido, debe ser >= 1.0)
    Cuando envía PUT /v1/zone-factors/ZONA_1
    Entonces retorna HTTP 400 con "Los factores deben ser >= 1.0"

  @regression @backend
  Scenario: TC-007.28 — Ejecutivo de Cuenta no puede actualizar factores de zona
    Dado que un Ejecutivo de Cuenta intenta actualizar factores
    Cuando envía PUT /v1/zone-factors/ZONA_1
    Entonces retorna HTTP 403 Forbidden

  Scenario Outline: TC-007.29 — Variantes de validación de factores de zona
    Dado que se intenta crear factores con factor_tev = <tev> y factor_fhm = <fhm>
    Cuando envía PUT /v1/zone-factors/ZONA_TEST
    Entonces la respuesta es "<resultado>"

    Examples:
      | tev  | fhm  | resultado           |
      | 1.15 | 1.25 | HTTP 200 válido     |
      | 1.0  | 1.0  | HTTP 200 válido     |
      | 0.95 | 1.25 | HTTP 400 inválido   |
      | 1.15 | 0.80 | HTTP 400 inválido   |
      | 0.0  | 0.0  | HTTP 400 inválido   |

  # ---------------------------------------------------------------------------
  # HU — Folio generation
  # ---------------------------------------------------------------------------

  @smoke @backend @critico
  Scenario: TC-007.30 — Generar folio secuencial único
    Dado que el contador de folios tiene current_value = 122
    Cuando plataforma-danos-back envía POST /v1/folios
    Entonces plataforma-core-ohs retorna HTTP 201 con { numero_folio: "COT-000123" }
    Y incrementa atómicamente el contador a current_value = 123

  @regression @backend @critico
  Scenario: TC-007.31 — Dos solicitudes concurrentes generan folios distintos
    Dado que plataforma-core-ohs usa findOneAndUpdate atómico con $inc
    Cuando dos solicitudes POST /v1/folios llegan simultáneamente
    Entonces cada una recibe un numero_folio diferente (sin colisión)
    Y el contador queda incrementado en +2

  @regression @backend
  Scenario: TC-007.32 — Solicitud de folio sin token de servicio es rechazada
    Dado que la solicitud POST /v1/folios no incluye token de servicio válido
    Cuando plataforma-core-ohs valida la autenticación
    Entonces retorna HTTP 401 Unauthorized
```

---

## SPEC-008: Autenticación y Roles

```gherkin
Feature: Autenticación y control de acceso basado en roles
  Como Ejecutivo de Cuenta
  Quiero iniciar sesión con mi email y contraseña corporativa
  Para acceder únicamente a las funciones que me corresponden según mi rol

  Background:
    Dado que Firebase Authentication está configurado con custom claims de rol
    Y plataforma-danos-back tiene el middleware verify_token activo en todos los endpoints

  # ---------------------------------------------------------------------------
  # HU-01: Login con email/contraseña
  # ---------------------------------------------------------------------------

  @smoke @frontend @critico
  Scenario: TC-008.01 — Login exitoso con credenciales válidas
    Dado que el Ejecutivo ingresa email = "ejecutivo@cotizador.co" y password = "Test1234!"
    Cuando hace clic en "Iniciar Sesión"
    Entonces Firebase autentica al usuario
    Y la SPA almacena el token en memoria (no en localStorage)
    Y extrae role = "Ejecutivo de Cuenta" desde los custom claims
    Y redirige a /cotizador

  @regression @frontend @critico
  Scenario: TC-008.02 — Login con contraseña incorrecta muestra error específico
    Dado que el Ejecutivo ingresa email válido y password incorrecto
    Cuando hace clic en "Iniciar Sesión"
    Entonces Firebase retorna auth/wrong-password
    Y la SPA muestra "Contraseña incorrecta. Intenta de nuevo."
    Y el campo password se resalta en rojo
    Y el usuario permanece en /login

  @regression @frontend
  Scenario: TC-008.03 — Login con email no registrado muestra error específico
    Dado que el Ejecutivo ingresa email = "noexiste@cotizador.co"
    Cuando hace clic en "Iniciar Sesión"
    Entonces Firebase retorna auth/user-not-found
    Y la SPA muestra "No existe una cuenta con este email."

  @regression @frontend
  Scenario: TC-008.04 — Login con campos vacíos bloqueado en cliente
    Dado que el Ejecutivo deja el campo email o password vacío
    Cuando hace clic en "Iniciar Sesión"
    Entonces la SPA valida en cliente y muestra "Campo requerido"
    Y no realiza ninguna llamada a Firebase

  # ---------------------------------------------------------------------------
  # HU-02: Proteger rutas SPA según rol
  # ---------------------------------------------------------------------------

  @smoke @frontend @critico
  Scenario: TC-008.05 — Usuario no autenticado es redirigido a /login
    Dado que no existe una sesión activa en AuthContext
    Cuando el usuario intenta acceder a /cotizador o cualquier ruta protegida
    Entonces ProtectedRoute redirige automáticamente a /login
    Y la URL destino se guarda para redirigir tras el login

  @regression @frontend @critico
  Scenario: TC-008.06 — Administrador del Sistema no puede acceder a rutas de Ejecutivo
    Dado que el usuario autenticado tiene role = "Administrador del Sistema"
    Cuando intenta navegar a /cotizador
    Entonces ProtectedRoute redirige a /forbidden
    Y la página muestra "Acceso denegado: tu rol no tiene permisos para esta sección"

  @regression @frontend
  Scenario: TC-008.07 — Token expirado redirige automáticamente a /login
    Dado que el token del Ejecutivo ha expirado
    Y onIdTokenChanged emite un evento de token renovado o nulo
    Cuando el usuario intenta navegar a cualquier ruta protegida
    Entonces AuthContext detecta la expiración y limpia el estado
    Y ProtectedRoute redirige a /login

  # ---------------------------------------------------------------------------
  # HU-03: Verificar token y rol en backend
  # ---------------------------------------------------------------------------

  @smoke @backend @critico
  Scenario: TC-008.08 — Request sin token es rechazado con 401
    Dado que se envía una solicitud a cualquier endpoint de plataforma-danos-back sin header Authorization
    Cuando el middleware verify_token evalúa la solicitud
    Entonces responde HTTP 401 Unauthorized
    Y el cuerpo contiene { "detail": "Token inválido o ausente" }

  @regression @backend @critico
  Scenario: TC-008.09 — Request con token válido y rol correcto es autorizado
    Dado que el token contiene claims { "role": "Ejecutivo de Cuenta" }
    Cuando se envía POST /api/v1/cotizaciones con el token en Authorization: Bearer
    Entonces verify_token decodifica el token exitosamente
    Y require_role("Ejecutivo de Cuenta") permite el acceso
    Y el endpoint responde HTTP 201

  @regression @backend @critico
  Scenario: TC-008.10 — Usuario sin custom claim role recibe 403
    Dado que el token es válido pero no contiene el campo "role" en los claims
    Cuando intenta acceder a cualquier endpoint protegido
    Entonces require_role responde HTTP 403 Forbidden
    Y el cuerpo contiene { "detail": "Usuario sin rol asignado. Contacte al administrador." }

  @regression @backend @critico
  Scenario: TC-008.11 — Usuario con rol incorrecto recibe 403
    Dado que el token contiene claims { "role": "Administrador del Sistema" }
    Cuando intenta acceder a POST /api/v1/cotizaciones (requiere "Ejecutivo de Cuenta")
    Entonces require_role responde HTTP 403 Forbidden
    Y el cuerpo contiene { "detail": "Permiso denegado: rol insuficiente" }

  @regression @backend
  Scenario: TC-008.12 — Token con firma alterada es rechazado con 401
    Dado que se envía un token con firma manipulada
    Cuando Firebase Admin SDK intenta verificarlo
    Entonces auth.verify_id_token lanza una excepción
    Y el middleware responde HTTP 401 Unauthorized

  # ---------------------------------------------------------------------------
  # HU-04: Asignar rol via script
  # ---------------------------------------------------------------------------

  @regression @backend
  Scenario: TC-008.13 — Asignar rol válido a usuario existente
    Dado que se ejecuta assign_role(uid="user-abc", role="Ejecutivo de Cuenta")
    Cuando Firebase Admin SDK procesa la asignación
    Entonces set_custom_user_claims se llama con {"role": "Ejecutivo de Cuenta"}
    Y el usuario obtiene el custom claim en su próximo token

  @regression @backend @critico
  Scenario: TC-008.14 — Intentar asignar rol inválido lanza ValueError
    Dado que se ejecuta assign_role(uid="user-abc", role="Gerente de Ventas")
    Cuando el script valida el rol
    Entonces lanza ValueError con mensaje "Rol inválido. Válidos: ['Ejecutivo de Cuenta', 'Administrador del Sistema']"
    Y no se llama a Firebase Admin SDK

  # ---------------------------------------------------------------------------
  # HU-05: Cerrar sesión
  # ---------------------------------------------------------------------------

  @smoke @frontend @critico
  Scenario: TC-008.15 — Cerrar sesión limpia estado y redirige a /login
    Dado que el Ejecutivo está autenticado y en /cotizador
    Cuando hace clic en el botón "Cerrar Sesión"
    Entonces la SPA llama signOut() de Firebase
    Y AuthContext limpia user, token y role a null
    Y React Router redirige automáticamente a /login

  @regression @frontend
  Scenario: TC-008.16 — Tras cerrar sesión no se puede acceder a rutas protegidas
    Dado que el Ejecutivo cerró sesión exitosamente
    Cuando intenta navegar manualmente a /cotizador
    Entonces ProtectedRoute detecta que no hay usuario autenticado
    Y redirige a /login

  @regression @frontend
  Scenario: TC-008.17 — Token no persiste en localStorage ni sessionStorage
    Dado que el Ejecutivo se autentica exitosamente
    Cuando se inspecciona localStorage y sessionStorage del navegador
    Entonces ninguno contiene el idToken ni el refreshToken
    Y el token solo existe en la memoria de AuthContext

  @regression @frontend
  Scenario: TC-008.18 — Interceptor Axios inyecta Bearer token en cada solicitud
    Dado que el Ejecutivo está autenticado con un token válido en memoria
    Cuando la SPA realiza cualquier solicitud HTTP a plataforma-danos-back
    Entonces el interceptor Axios añade el header Authorization: Bearer <token>
    Y el backend puede verificar el token correctamente
```

---

## Resumen de Cobertura por Spec

| Spec | HUs | Scenarios Total | @smoke | @regression | @critico |
|------|-----|-----------------|--------|-------------|---------|
| SPEC-001 | 2 | 6 | 2 | 4 | 1 |
| SPEC-002 | 3 | 12 | 5 | 7 | 5 |
| SPEC-003 | 4 | 18 | 5 | 13 | 8 |
| SPEC-004 | 6 | 24 | 7 | 17 | 11 |
| SPEC-005 | 5 | 16 | 5 | 11 | 8 |
| SPEC-006 | 4 | 13 | 5 | 8 | 8 |
| SPEC-007 | 6 | 32 | 10 | 22 | 14 |
| SPEC-008 | 5 | 18 | 6 | 12 | 10 |
| **Total** | **35** | **139** | **45** | **94** | **65** |

---

## Criterios de Calidad de los Tests

- **Cobertura mínima:** 80% en lógica de negocio (quality gate bloqueante en CI)
- **Estructura AAA:** Dado (arrange) / Cuando (act) / Entonces (assert)
- **Independencia:** Cada scenario puede ejecutarse solo y en cualquier orden
- **Aislamiento:** Mockear dependencias externas (core-ohs, Firebase, MongoDB) en tests unitarios
- **Datos colombianos:** NIT 9 dígitos, Cédula 8-10 dígitos, CP 6 dígitos
- **Sin sleep():** Usar mocks deterministicos para tiempo y servicios externos
- **Tags:** Todo scenario debe tener al menos `@backend` o `@frontend` más `@smoke` o `@regression`
