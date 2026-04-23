package com.sofka.cotizador.domain.service;

import com.sofka.cotizador.domain.model.User;
import com.sofka.cotizador.domain.model.vo.Role;
import com.sofka.cotizador.domain.port.in.LoginCommand;
import com.sofka.cotizador.domain.port.in.LoginResult;
import com.sofka.cotizador.domain.port.out.UserRepositoryPort;
import com.sofka.cotizador.infrastructure.config.security.JwtService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests unitarios para LoginService.
 * HU-01: CRITERIO-1.1, CRITERIO-1.2, CRITERIO-1.3.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("LoginService")
class LoginServiceTest {

    @Mock
    private UserRepositoryPort userRepository;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private LoginService loginService;

    // -------------------------------------------------------------------------
    // CRITERIO-1.1: login exitoso con credenciales validas
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("execute: credenciales validas retorna LoginResult con token")
    void execute_credencialesValidas_retornaToken() {
        // GIVEN
        UUID userId = UUID.randomUUID();
        User user = new User(userId, "ejecutivo@ohs.com", "$2a$hash", Role.EJECUTIVO_CUENTA, true, Instant.now());

        when(userRepository.findByEmail("ejecutivo@ohs.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "$2a$hash")).thenReturn(true);
        when(jwtService.generateToken(userId, "ejecutivo@ohs.com", Role.EJECUTIVO_CUENTA))
                .thenReturn("jwt-token-generado");
        when(jwtService.getExpiresAt()).thenReturn(Instant.now().plusSeconds(28800));

        // WHEN
        LoginResult result = loginService.execute(new LoginCommand("ejecutivo@ohs.com", "password123"));

        // THEN
        assertThat(result.token()).isEqualTo("jwt-token-generado");
        assertThat(result.role()).isEqualTo("EJECUTIVO_CUENTA");
        assertThat(result.expiresAt()).isAfter(Instant.now());
    }

    // -------------------------------------------------------------------------
    // CRITERIO-1.2: password incorrecto retorna HTTP 401
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("execute: password incorrecto lanza ResponseStatusException 401")
    void execute_passwordIncorrecto_lanza401() {
        // GIVEN
        UUID userId = UUID.randomUUID();
        User user = new User(userId, "ejecutivo@ohs.com", "$2a$hash", Role.EJECUTIVO_CUENTA, true, Instant.now());

        when(userRepository.findByEmail("ejecutivo@ohs.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("contrasena-incorrecta", "$2a$hash")).thenReturn(false);

        // WHEN / THEN
        assertThatThrownBy(() ->
                loginService.execute(new LoginCommand("ejecutivo@ohs.com", "contrasena-incorrecta")))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> {
                    ResponseStatusException rse = (ResponseStatusException) ex;
                    assertThat(rse.getStatusCode().value()).isEqualTo(HttpStatus.UNAUTHORIZED.value());
                    assertThat(rse.getReason()).isEqualTo("Credenciales invalidas");
                });

        verify(jwtService, never()).generateToken(any(), anyString(), any());
    }

    // -------------------------------------------------------------------------
    // CRITERIO-1.3: email no registrado retorna HTTP 401
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("execute: email no registrado lanza ResponseStatusException 401")
    void execute_emailNoRegistrado_lanza401() {
        // GIVEN
        when(userRepository.findByEmail("noexiste@ohs.com")).thenReturn(Optional.empty());

        // WHEN / THEN
        assertThatThrownBy(() ->
                loginService.execute(new LoginCommand("noexiste@ohs.com", "cualquier-password")))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> {
                    ResponseStatusException rse = (ResponseStatusException) ex;
                    assertThat(rse.getStatusCode().value()).isEqualTo(HttpStatus.UNAUTHORIZED.value());
                    assertThat(rse.getReason()).isEqualTo("Credenciales invalidas");
                });

        verify(jwtService, never()).generateToken(any(), anyString(), any());
    }

    // -------------------------------------------------------------------------
    // CRITERIO-1.3 (inactivo): usuario inactivo retorna HTTP 403
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("execute: usuario inactivo lanza ResponseStatusException 403")
    void execute_usuarioInactivo_lanza403() {
        // GIVEN
        UUID userId = UUID.randomUUID();
        User usuarioInactivo = new User(userId, "inactivo@ohs.com", "$2a$hash",
                Role.EJECUTIVO_CUENTA, false, Instant.now());

        when(userRepository.findByEmail("inactivo@ohs.com")).thenReturn(Optional.of(usuarioInactivo));

        // WHEN / THEN
        assertThatThrownBy(() ->
                loginService.execute(new LoginCommand("inactivo@ohs.com", "password123")))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> {
                    ResponseStatusException rse = (ResponseStatusException) ex;
                    assertThat(rse.getStatusCode().value()).isEqualTo(HttpStatus.FORBIDDEN.value());
                    assertThat(rse.getReason()).contains("inactivo");
                });

        verify(jwtService, never()).generateToken(any(), anyString(), any());
    }
}
