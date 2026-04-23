package com.sofka.cotizador.domain.model;

import com.sofka.cotizador.domain.model.vo.Role;

import java.time.Instant;
import java.util.UUID;

/**
 * Entidad de dominio User. CERO dependencias de Spring o JPA.
 * Representa a un usuario del sistema con sus credenciales y rol.
 */
public class User {

    private final UUID id;
    private final String email;
    private final String passwordHash;
    private final Role role;
    private final boolean active;
    private final Instant createdAt;

    public User(UUID id, String email, String passwordHash, Role role, boolean active, Instant createdAt) {
        if (id == null) throw new IllegalArgumentException("El id no puede ser nulo");
        if (email == null || email.isBlank()) throw new IllegalArgumentException("El email es obligatorio");
        if (passwordHash == null || passwordHash.isBlank()) throw new IllegalArgumentException("El hash de contrasena es obligatorio");
        if (role == null) throw new IllegalArgumentException("El rol es obligatorio");
        this.id = id;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.active = active;
        this.createdAt = createdAt != null ? createdAt : Instant.now();
    }

    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public Role getRole() { return role; }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }
}
