package com.sofka.cotizador.domain.port.out;

import com.sofka.cotizador.domain.model.User;

import java.util.Optional;
import java.util.UUID;

/**
 * Puerto de salida para acceso a datos de usuarios.
 * El dominio depende de esta interfaz; la infraestructura la implementa.
 */
public interface UserRepositoryPort {

    Optional<User> findByEmail(String email);

    Optional<User> findById(UUID id);

    User save(User user);

    boolean existsByEmail(String email);
}
