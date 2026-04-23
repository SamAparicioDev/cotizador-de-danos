package com.sofka.coreOhs.domain.agent.model;

import com.sofka.coreOhs.domain.agent.model.vo.TipoIdentificacion;

import java.time.Instant;
import java.util.UUID;

/**
 * Aggregate root del dominio Agent.
 * Representa un agente/broker asegurador en el catálogo centralizado.
 * Invariante: activo=true por defecto; desactivar() lo marca inactivo (soft delete).
 */
public class Agent {

    private final UUID id;
    private String nombre;
    private final TipoIdentificacion tipoIdentificacion;
    private final String numeroIdentificacion;
    private String email;
    private String telefono;
    private boolean activo;
    private final Instant createdAt;
    private Instant updatedAt;

    private Agent(UUID id, String nombre, TipoIdentificacion tipoIdentificacion,
                  String numeroIdentificacion, String email, String telefono,
                  boolean activo, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.nombre = nombre;
        this.tipoIdentificacion = tipoIdentificacion;
        this.numeroIdentificacion = numeroIdentificacion;
        this.email = email;
        this.telefono = telefono;
        this.activo = activo;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Factory method para crear un nuevo agente con estado inicial válido.
     * El agente se crea como activo por defecto.
     */
    public static Agent crear(String nombre, TipoIdentificacion tipoIdentificacion,
                              String numeroIdentificacion, String email, String telefono) {
        Instant now = Instant.now();
        return new Agent(
                UUID.randomUUID(),
                nombre,
                tipoIdentificacion,
                numeroIdentificacion,
                email,
                telefono,
                true,
                now,
                now
        );
    }

    /**
     * Reconstruye un Agent desde persistencia (no genera nuevo UUID ni timestamps).
     */
    public static Agent reconstituir(UUID id, String nombre, TipoIdentificacion tipoIdentificacion,
                                     String numeroIdentificacion, String email, String telefono,
                                     boolean activo, Instant createdAt, Instant updatedAt) {
        return new Agent(id, nombre, tipoIdentificacion, numeroIdentificacion,
                email, telefono, activo, createdAt, updatedAt);
    }

    /**
     * Marca el agente como inactivo (soft delete).
     */
    public void desactivar() {
        this.activo = false;
        this.updatedAt = Instant.now();
    }

    /**
     * Actualiza los datos modificables del agente.
     * numero_identificacion y tipoIdentificacion son inmutables una vez creados.
     */
    public void actualizar(String nombre, String email, String telefono) {
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getNombre() { return nombre; }
    public TipoIdentificacion getTipoIdentificacion() { return tipoIdentificacion; }
    public String getNumeroIdentificacion() { return numeroIdentificacion; }
    public String getEmail() { return email; }
    public String getTelefono() { return telefono; }
    public boolean isActivo() { return activo; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
