-- V011: Aggregate Cotizacion — tabla principal del módulo SPEC-002.
-- Usa modelo híbrido: columnas relacionales + JSONB para arrays de dominio.
-- Índice por usuario_modifico+updated_at para listar cotizaciones del ejecutivo.
CREATE TABLE cotizaciones (
    id                       UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    numero_folio             VARCHAR(20) UNIQUE NOT NULL,
    estado_cotizacion        VARCHAR(20) NOT NULL DEFAULT 'BORRADOR',
    version                  INTEGER NOT NULL DEFAULT 1,
    usuario_modifico         VARCHAR(255) NOT NULL,
    datos_asegurado          JSONB,
    ubicaciones              JSONB NOT NULL DEFAULT '[]',
    coberturas_por_ubicacion JSONB NOT NULL DEFAULT '[]',
    finanzas                 JSONB,
    agente_id                UUID,
    vigencia_inicio          DATE,
    vigencia_fin             DATE,
    created_at               TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at               TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Búsqueda directa por folio (único, usado en GET /cotizaciones/{folio})
CREATE UNIQUE INDEX idx_cotizaciones_folio ON cotizaciones(numero_folio);

-- Listado paginado de cotizaciones del ejecutivo ordenado por fecha descendente
CREATE INDEX idx_cotizaciones_usuario_fecha ON cotizaciones(usuario_modifico, updated_at DESC);
