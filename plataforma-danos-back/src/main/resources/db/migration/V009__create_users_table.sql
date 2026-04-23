-- V009__create_users_table.sql
-- Tabla de usuarios del sistema con roles y autenticacion BCrypt

CREATE TABLE users (
    id          UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    email       VARCHAR(255) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,    -- BCrypt hash (strength=12)
    role        VARCHAR(50)  NOT NULL     CHECK (role IN ('EJECUTIVO_CUENTA', 'ADMINISTRADOR')),
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_users_email ON users(email);

COMMENT ON TABLE users IS 'Usuarios del sistema Cotizador de Danos con autenticacion JWT';
COMMENT ON COLUMN users.password IS 'Hash BCrypt con strength=12. Nunca texto plano.';
COMMENT ON COLUMN users.role IS 'Rol del usuario: EJECUTIVO_CUENTA o ADMINISTRADOR';
COMMENT ON COLUMN users.active IS 'Usuarios inactivos no pueden autenticarse (HTTP 403)';
