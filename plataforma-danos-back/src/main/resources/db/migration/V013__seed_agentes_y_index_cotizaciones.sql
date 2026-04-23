-- V013__seed_agentes_y_index_cotizaciones.sql
-- Indice en cotizaciones(agente_id) para acelerar consultas por agente.
-- La tabla cotizaciones y sus columnas fueron creadas por SPEC-002 en V011.
-- No se requiere ALTER TABLE — todos los campos ya existen en V011.

-- Caso de uso: filtrar cotizaciones por agente asignado (queries frecuentes en dashboard)
CREATE INDEX IF NOT EXISTS idx_cotizaciones_agente ON cotizaciones(agente_id);
