-- V1: Tabla de agentes aseguradores (brokers/ejecutivos)
-- Catálogo centralizado; plataforma-danos-back consulta, nunca escribe.
CREATE TABLE agents (
    id                     UUID          PRIMARY KEY,
    nombre                 VARCHAR(255)  NOT NULL,
    tipo_identificacion    VARCHAR(20)   NOT NULL,
    numero_identificacion  VARCHAR(50)   UNIQUE NOT NULL,
    email                  VARCHAR(255)  UNIQUE NOT NULL,
    telefono               VARCHAR(20),
    activo                 BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at             TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at             TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

-- Índice para consultas por estado activo (soft delete pattern)
CREATE INDEX idx_agents_activo ON agents(activo);

-- Índice para búsquedas por numero de identificación
CREATE INDEX idx_agents_numero_id ON agents(numero_identificacion);
