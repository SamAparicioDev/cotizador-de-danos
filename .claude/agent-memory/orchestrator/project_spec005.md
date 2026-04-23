---
name: SPEC-005 coberturas y garantias implementada
description: Coberturas por ubicación implementadas en plataforma-danos-back + cotizador-danos-web; rama feature/SPEC-005-coberturas-y-garantias desde sprint-01
type: project
---

SPEC-005 (Selección de Coberturas y Garantías por Ubicación) implementada completa el 2026-04-21.

**Why:** Feature crítico del flujo de cotización — pantalla /technical-info entre ubicaciones y cálculo.

**Archivos clave creados:**

Backend (plataforma-danos-back):
- `domain/model/Cobertura.java` — entidad con validaciones
- `domain/model/CoberturaPorUbicacion.java` — agregado por ubicación
- `domain/model/vo/SumaAsegurada.java`, `Deducible.java`, `TasaBase.java` — value objects
- `domain/model/Garantia.java` — record
- `domain/port/out/FireTariffLookupPort.java`, `CatalogoCoberturaPort.java` — output ports
- `domain/port/in/GestionCoberturasUseCase.java` — input port
- `domain/service/GestionCoberturasService.java` — service con lógica de timeout
- `infrastructure/adapter/out/client/FireTariffHttpAdapter.java` — GET /v1/tariffs/fire?clave_incendio=
- `infrastructure/adapter/out/client/CatalogoCoberturaHttpAdapter.java` — GET /v1/coverages
- `infrastructure/adapter/out/persistence/entity/CoberturaPorUbicacionDoc.java`, `CoberturaDoc.java`, `DeducibleDoc.java`
- `infrastructure/exception/FireTariffNotFoundException.java`, `CatalogoNoDisponibleException.java`
- `db/migration/V015__add_coberturas_por_ubicacion.sql` — columna JSONB + índice GIN
- DTOs: `GuardarCoberturasRequest`, `CoberturaRequest`, `DeducibleRequest`, `CatalogoCoberturaResponse`, `GarantiaResponse`, `CoberturaPorUbicacionResponse`

plataforma-core-ohs:
- `CoverageController.java` — GET /v1/coverages (catálogo estático)
- `dto/CoverageResponse.java`
- Extendido `FireTariffController.java` — GET /v1/tariffs/fire?clave_incendio={clave}

Frontend (cotizador-danos-web):
- `domain/quotes/model/cobertura.model.ts`
- `domain/quotes/port/cobertura.repository.port.ts`
- `infrastructure/quotes/http/coberturas-http.repository.ts`
- `application/quotes/coberturas.usecase.ts`
- `ui/quotes/pages/technical-info.page.ts`
- `ui/quotes/components/coberturas-tabla.component.ts`
- `ui/quotes/components/conflicto-version-modal.component.ts`
- Ruta `/quotes/:folio/technical-info` agregada en app.routes.ts
- Botón "Siguiente" en UbicacionesPageComponent navega a technical-info

Tests:
- `GestionCoberturasServiceTest.java` — 7 tests (happy path, versión, suma inválida, timeout, tariff not found)
- `CoberturasControllerTest.java` — 6 tests (@WebMvcTest)
- `technical-info.page.spec.ts` — 5 tests (Jest)

**Decisión clave:** Timeout de core-ohs al obtener tasa incendio → guarda con tasaBase=null (entrada manual), no bloquea. FireTariffNotFoundException (404) → propaga como 422.

**How to apply:** El campo en spec y código tiene typo: `coberturasPorlubicacion` (l minúscula). Mantener consistente.
