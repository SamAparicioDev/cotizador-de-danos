-- V4: Tabla de factores de zona (TEV y FHM)
-- TEV = factor técnico de zona, FHM = factor histórico de mortalidad.
-- Usados por plataforma-danos-back en cálculo de primas (SPEC-006).
CREATE TABLE zone_factors (
    nivel_zona   VARCHAR(10)    PRIMARY KEY,
    factor_tev   DECIMAL(8, 4)  NOT NULL CHECK (factor_tev > 0),
    factor_fhm   DECIMAL(8, 4)  NOT NULL CHECK (factor_fhm > 0),
    updated_at   TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);
