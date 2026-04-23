package com.sofka.cotizador.infrastructure.adapter.out.persistence;

import com.sofka.cotizador.domain.model.User;
import com.sofka.cotizador.domain.port.out.UserRepositoryPort;
import com.sofka.cotizador.infrastructure.adapter.out.persistence.mapper.UserMapper;
import com.sofka.cotizador.infrastructure.adapter.out.persistence.repository.UserJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * Adaptador de salida: implementa UserRepositoryPort usando Spring Data JPA.
 * Traduce entre entidades JPA y modelos de dominio a traves de UserMapper.
 */
@Component
@RequiredArgsConstructor
public class UserJpaAdapter implements UserRepositoryPort {

    private final UserJpaRepository jpaRepository;
    private final UserMapper mapper;

    @Override
    public Optional<User> findByEmail(String email) {
        return jpaRepository.findByEmail(email)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public User save(User user) {
        var entity = mapper.toEntity(user);
        var saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpaRepository.existsByEmail(email);
    }
}
