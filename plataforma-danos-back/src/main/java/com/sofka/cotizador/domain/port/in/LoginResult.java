package com.sofka.cotizador.domain.port.in;

import java.time.Instant;

/**
 * Resultado del caso de uso de login.
 * Contiene el token JWT generado, el rol y la fecha de expiracion.
 */
public record LoginResult(String token, String role, Instant expiresAt) {}
