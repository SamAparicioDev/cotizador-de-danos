# Contexto: plataforma-danos-back

## Descripción
Microservicio encargado de la persistencia de la cotización y la ejecución de las reglas de negocio de seguros de daños. Actúa como el Agregado Raíz (Aggregate Root).

## Responsabilidades
- **Persistencia Parcial:** Implementar `PATCH` o actualizaciones de secciones específicas (datosGenerales, ubicaciones, coberturas).
- **Versionado Optimista:** Control de concurrencia mediante el campo `version` para evitar sobrescritura de datos.
- **Motor de Cálculo:** Orquestar el cálculo de Prima Neta y Comercial consumiendo factores de `plataforma-core-ohs`.
- **Idempotencia:** Garantizar que la creación de folios sea única por solicitud.

## Modelo de Datos (Agregado)
- **ID:** `numeroFolio` (PK).
- **Secciones:** `datosAsegurado`, `configuracionLayout`, `ubicaciones[]`, `finanzas`.
- **Metadatos:** `version`, `fechaUltimaActualizacion`, `usuarioModifico`.

## Integración
- Depende de `plataforma-core-ohs` para: Catálogos, Validación de CP y Tarifas técnicas.