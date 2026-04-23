package com.sofka.cotizador.infrastructure.config.security;

import com.sofka.cotizador.domain.model.vo.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests unitarios para JwtService.
 * Cubre CRITERIO-2.1, CRITERIO-2.2, CRITERIO-2.3 del backend (HU-03).
 */
@DisplayName("JwtService")
class JwtServiceTest {

    // Base64 de 32 bytes valido para HMAC-SHA256
    private static final String TEST_SECRET =
            "dGVzdC1zZWNyZXQta2V5LW11c3QtYmUtYXQtbGVhc3QtMjU2LWJpdHMtbG9uZw==";

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secret", TEST_SECRET);
        ReflectionTestUtils.setField(jwtService, "expirationHours", 8L);
    }

    // -------------------------------------------------------------------------
    // CRITERIO-3.1 / CRITERIO-2.1 (backend): JWT generado contiene claims correctos
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("generateToken: retorna JWT firmado con claims sub, email y role")
    void generateToken_retornaTokenFirmado() {
        // GIVEN
        UUID userId = UUID.randomUUID();
        String email = "ejecutivo@ohs.com";
        Role role = Role.EJECUTIVO_CUENTA;

        // WHEN
        String token = jwtService.generateToken(userId, email, role);

        // THEN
        assertThat(token).isNotBlank();
        Claims claims = jwtService.validateAndExtract(token);
        assertThat(claims.getSubject()).isEqualTo(userId.toString());
        assertThat(claims.get("email", String.class)).isEqualTo(email);
        assertThat(claims.get("role", String.class)).isEqualTo("EJECUTIVO_CUENTA");
        assertThat(claims.getIssuedAt()).isNotNull();
        assertThat(claims.getExpiration()).isNotNull();
    }

    @Test
    @DisplayName("validateAndExtract: token valido retorna claims completos")
    void validateAndExtract_tokenValido_retornaClaims() {
        // GIVEN
        UUID userId = UUID.randomUUID();
        String token = jwtService.generateToken(userId, "admin@ohs.com", Role.ADMINISTRADOR);

        // WHEN
        Claims claims = jwtService.validateAndExtract(token);

        // THEN
        assertThat(claims.getSubject()).isEqualTo(userId.toString());
        assertThat(claims.get("role", String.class)).isEqualTo("ADMINISTRADOR");
    }

    // -------------------------------------------------------------------------
    // CRITERIO-2.2 (backend): JWT expirado lanza ExpiredJwtException
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("validateAndExtract: token expirado lanza ExpiredJwtException")
    void validateAndExtract_tokenExpirado_lanzaExpiredJwtException() {
        // GIVEN
        UUID userId = UUID.randomUUID();
        String expiredToken = jwtService.generateExpiredToken(userId, "test@ohs.com", Role.EJECUTIVO_CUENTA);

        // WHEN / THEN
        assertThatThrownBy(() -> jwtService.validateAndExtract(expiredToken))
                .isInstanceOf(ExpiredJwtException.class);
    }

    // -------------------------------------------------------------------------
    // CRITERIO-2.3 (backend): JWT firmado con secret distinto lanza JwtException
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("validateAndExtract: firma invalida lanza JwtException")
    void validateAndExtract_firmaInvalida_lanzaJwtException() {
        // GIVEN
        JwtService otroService = new JwtService();
        // Secret diferente
        ReflectionTestUtils.setField(otroService, "secret",
                "b3Ryby1zZWNyZXQta2V5LW11c3QtYmUtYXQtbGVhc3QtMjU2LWJpdHMtbG9uZw==");
        ReflectionTestUtils.setField(otroService, "expirationHours", 8L);

        String tokenConFirmaExterna = otroService.generateToken(
                UUID.randomUUID(), "otro@ohs.com", Role.EJECUTIVO_CUENTA);

        // WHEN / THEN
        assertThatThrownBy(() -> jwtService.validateAndExtract(tokenConFirmaExterna))
                .isInstanceOf(JwtException.class);
    }
}
