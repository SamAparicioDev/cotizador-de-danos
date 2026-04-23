-- V014: Agrega columna ubicaciones como JSONB al agregado cotizaciones (SPEC-004)
-- Permite almacenar el array de ubicaciones con su enriquecimiento de zona (CAT/FHM)
ALTER TABLE cotizaciones ADD COLUMN IF NOT EXISTS ubicaciones JSONB NOT NULL DEFAULT '[]';

-- Indice GIN para consultas sobre el array de ubicaciones
CREATE INDEX IF NOT EXISTS idx_cotizaciones_ubicaciones ON cotizaciones USING GIN (ubicaciones jsonb_path_ops);
