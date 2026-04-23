ALTER TABLE cotizaciones ADD COLUMN IF NOT EXISTS coberturas_por_ubicacion jsonb DEFAULT '[]';
CREATE INDEX IF NOT EXISTS idx_cotizaciones_coberturas_ubicacion ON cotizaciones USING GIN (coberturas_por_ubicacion);
