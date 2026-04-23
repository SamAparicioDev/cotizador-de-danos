-- V2: Tabla de códigos postales y zonas geográficas
-- codigo_postal es PK (exactamente 6 dígitos numéricos).
CREATE TABLE zip_codes (
    codigo_postal  VARCHAR(6)    PRIMARY KEY,
    nivel_zona     VARCHAR(10)   NOT NULL,
    colonia        VARCHAR(255),
    municipio      VARCHAR(255),
    estado_geo     VARCHAR(255),
    updated_at     TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

-- Índice para filtrado por zona geográfica (consulta frecuente)
CREATE INDEX idx_zip_codes_zona ON zip_codes(nivel_zona);
