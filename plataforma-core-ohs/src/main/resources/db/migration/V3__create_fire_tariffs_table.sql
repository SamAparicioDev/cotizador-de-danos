-- V3: Tabla de tarifas base de incendio por clave de cobertura
-- Usada por plataforma-danos-back para cálculos de prima.
CREATE TABLE fire_tariffs (
    clave_incendio  VARCHAR(20)     PRIMARY KEY,
    tasa_base       DECIMAL(10, 6)  NOT NULL CHECK (tasa_base > 0),
    descripcion     VARCHAR(255),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);
