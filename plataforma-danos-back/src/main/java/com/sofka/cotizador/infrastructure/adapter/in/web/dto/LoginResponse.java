package com.sofka.cotizador.infrastructure.adapter.in.web.dto;

import java.time.Instant;

/**
 * DTO de respuesta del endpoint POST /api/v1/auth/login.
 * Contiene el JWT, el rol y el instante de expiracion en formato ISO-8601.
 */
public record LoginResponse(String token, String role, Instant expiresAt) {}
