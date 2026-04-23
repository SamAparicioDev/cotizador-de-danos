-- V012: Tabla de idempotency keys para POST /api/v1/cotizaciones (SPEC-002).
-- Garantiza que reintentos con el mismo Idempotency-Key retornen la misma respuesta.
-- La clave es un UUID v4 enviado por el cliente en el header Idempotency-Key.
CREATE TABLE idempotency_keys (
    key         VARCHAR(36) PRIMARY KEY,
    response    JSONB NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Índice para limpieza programada de registros expirados (> 24h)
CREATE INDEX idx_idempotency_keys_created ON idempotency_keys(created_at);
