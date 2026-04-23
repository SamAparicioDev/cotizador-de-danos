package com.sofka.cotizador.infrastructure.adapter.out.persistence;

import com.sofka.cotizador.domain.port.out.IdempotencyKeyRepositoryPort;
import com.sofka.cotizador.infrastructure.adapter.out.persistence.entity.IdempotencyKeyEntity;
import com.sofka.cotizador.infrastructure.adapter.out.persistence.repository.IdempotencyKeyJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Adaptador de salida: implementa IdempotencyKeyRepositoryPort usando Spring Data JPA.
 * SPEC-002 — Gestión de Folio de Cotización.
 */
@Component
@RequiredArgsConstructor
public class IdempotencyKeyJpaAdapter implements IdempotencyKeyRepositoryPort {

    private final IdempotencyKeyJpaRepository jpaRepository;

    @Override
    public Optional<String> findResponseByKey(String key) {
        return jpaRepository.findById(key)
                .map(IdempotencyKeyEntity::getResponse);
    }

    @Override
    public void save(String key, String response) {
        IdempotencyKeyEntity entity = IdempotencyKeyEntity.builder()
                .key(key)
                .response(response)
                .build();
        jpaRepository.save(entity);
    }
}
