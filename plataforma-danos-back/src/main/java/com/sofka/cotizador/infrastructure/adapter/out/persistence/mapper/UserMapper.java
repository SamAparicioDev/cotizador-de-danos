package com.sofka.cotizador.infrastructure.adapter.out.persistence.mapper;

import com.sofka.cotizador.domain.model.User;
import com.sofka.cotizador.domain.model.vo.Role;
import com.sofka.cotizador.infrastructure.adapter.out.persistence.entity.UserEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper entre la entidad JPA UserEntity y el modelo de dominio User.
 * Unica clase con conocimiento de ambas capas (infrastructure y domain).
 */
@Component
public class UserMapper {

    public User toDomain(UserEntity entity) {
        return new User(
                entity.getId(),
                entity.getEmail(),
                entity.getPassword(),
                Role.valueOf(entity.getRole()),
                entity.isActive(),
                entity.getCreatedAt()
        );
    }

    public UserEntity toEntity(User user) {
        return UserEntity.builder()
                .id(user.getId())
                .email(user.getEmail())
                .password(user.getPasswordHash())
                .role(user.getRole().name())
                .active(user.isActive())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
