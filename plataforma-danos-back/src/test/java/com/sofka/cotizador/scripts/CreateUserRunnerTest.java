package com.sofka.cotizador.scripts;

import com.sofka.cotizador.domain.port.out.UserRepositoryPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests unitarios para CreateUserRunner.
 * HU-04: CRITERIO-4.3 (email duplicado) y validacion de rol invalido.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CreateUserRunner")
class CreateUserRunnerTest {

    @Mock
    private UserRepositoryPort userRepository;

    @Mock
    private BCryptPasswordEncoder encoder;

    @InjectMocks
    private CreateUserRunner runner;

    // -------------------------------------------------------------------------
    // CRITERIO-4.3: rol invalido lanza IllegalArgumentException
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("run: rol invalido lanza IllegalArgumentException")
    void run_rolInvalido_lanzaIllegalArgument() {
        // GIVEN
        String[] args = {"user@ohs.com", "Password123!", "ROL_INEXISTENTE"};

        // WHEN / THEN
        assertThatThrownBy(() -> runner.run(args))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Rol invalido");

        verify(userRepository, never()).save(any());
    }

    // -------------------------------------------------------------------------
    // CRITERIO-4.3: email duplicado lanza IllegalStateException
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("run: email duplicado lanza IllegalStateException sin insertar")
    void run_emailDuplicado_lanzaIllegalState() {
        // GIVEN
        String email = "existente@ohs.com";
        when(userRepository.existsByEmail(email)).thenReturn(true);
        String[] args = {email, "Password123!", "EJECUTIVO_CUENTA"};

        // WHEN / THEN
        assertThatThrownBy(() -> runner.run(args))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Email ya registrado: " + email);

        verify(userRepository, never()).save(any());
    }
}
