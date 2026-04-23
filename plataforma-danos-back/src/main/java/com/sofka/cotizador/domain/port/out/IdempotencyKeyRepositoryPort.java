package com.sofka.cotizador.domain.port.out;

import java.util.Optional;

/**
 * Puerto de salida para persistencia de claves de idempotencia.
 * Garantiza que reintentos con el mismo Idempotency-Key retornen la misma respuesta.
 * SPEC-002 — Gestión de Folio de Cotización.
 */
public interface IdempotencyKeyRepositoryPort {

    /**
     * Busca una respuesta cacheada por clave de idempotencia.
     *
     * @param key UUID v4 enviado en el header Idempotency-Key
     * @return JSON de la respuesta original, si existe
     */
    Optional<String> findResponseByKey(String key);

    /**
     * Persiste la clave de idempotencia junto con la respuesta serializada.
     *
     * @param key      UUID v4 de la clave
     * @param response JSON serializado de la respuesta
     */
    void save(String key, String response);
}
