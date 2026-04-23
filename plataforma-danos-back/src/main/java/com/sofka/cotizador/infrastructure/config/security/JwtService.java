package com.sofka.cotizador.infrastructure.config.security;

import com.sofka.cotizador.domain.model.vo.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

/**
 * Servicio responsable de generar y validar JWT con JJWT 0.12.x.
 * Algoritmo: HMAC-SHA256. Secreto inyectado por variable de entorno JWT_SECRET.
 */
@Service
@Slf4j
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration-hours:8}")
    private long expirationHours;

    /**
     * Genera un JWT firmado con los claims del usuario.
     * Claims incluidos: sub (userId), email, role, iat, exp.
     */
    public String generateToken(UUID userId, String email, Role role) {
        Instant now = Instant.now();
        Instant expiry = now.plus(expirationHours, ChronoUnit.HOURS);

        return Jwts.builder()
                .subject(userId.toString())
                .claim("email", email)
                .claim("role", role.name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(signingKey())
                .compact();
    }

    /**
     * Genera un JWT con expiracion en el pasado para pruebas.
     * Solo usar en contexto de testing.
     */
    public String generateExpiredToken(UUID userId, String email, Role role) {
        Instant past = Instant.now().minus(1, ChronoUnit.HOURS);
        return Jwts.builder()
                .subject(userId.toString())
                .claim("email", email)
                .claim("role", role.name())
                .issuedAt(Date.from(past.minus(2, ChronoUnit.HOURS)))
                .expiration(Date.from(past))
                .signWith(signingKey())
                .compact();
    }

    /**
     * Valida el token y extrae los claims.
     * Lanza ExpiredJwtException si el token expiro.
     * Lanza JwtException si la firma es invalida o el token esta malformado.
     */
    public Claims validateAndExtract(String token) {
        return Jwts.parser()
                .verifyWith(signingKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Calcula el instante de expiracion de un token recien generado.
     */
    public Instant getExpiresAt() {
        return Instant.now().plus(expirationHours, ChronoUnit.HOURS);
    }

    private SecretKey signingKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }
}
