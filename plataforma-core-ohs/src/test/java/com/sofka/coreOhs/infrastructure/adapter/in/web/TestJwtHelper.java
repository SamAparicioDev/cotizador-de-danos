package com.sofka.coreOhs.infrastructure.adapter.in.web;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;

/**
 * Utilidad para generar tokens JWT de prueba en los tests de controladores.
 * Usa la misma clave base64 que application-test.yml.
 */
public class TestJwtHelper {

    private static final String BASE64_SECRET =
            "dGVzdC1zZWNyZXQtbWluaW11bS0zMi1ieXRlcy1mb3ItaG1hYy1zaGEyNTY=";

    private static final SecretKey SECRET_KEY =
            Keys.hmacShaKeyFor(Base64.getDecoder().decode(BASE64_SECRET));

    /**
     * Genera un token valido con el rol indicado (sin prefijo ROLE_).
     */
    public static String generateToken(String role) {
        return Jwts.builder()
                .subject("test-user")
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3_600_000L))
                .signWith(SECRET_KEY)
                .compact();
    }

    /**
     * Genera un token expirado.
     */
    public static String generateExpiredToken(String role) {
        return Jwts.builder()
                .subject("test-user")
                .claim("role", role)
                .issuedAt(new Date(System.currentTimeMillis() - 7_200_000L))
                .expiration(new Date(System.currentTimeMillis() - 3_600_000L))
                .signWith(SECRET_KEY)
                .compact();
    }
}
