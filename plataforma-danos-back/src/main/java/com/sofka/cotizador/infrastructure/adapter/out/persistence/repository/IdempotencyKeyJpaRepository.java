package com.sofka.cotizador.infrastructure.adapter.out.persistence.repository;

import com.sofka.cotizador.infrastructure.adapter.out.persistence.entity.IdempotencyKeyEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA repository para idempotency_keys.
 * SPEC-002 — Gestión de Folio de Cotización.
 */
public interface IdempotencyKeyJpaRepository extends JpaRepository<IdempotencyKeyEntity, String> {
}
