package com.sofka.cotizador.infrastructure.adapter.in.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sofka.cotizador.domain.port.in.LoginCommand;
import com.sofka.cotizador.domain.port.in.LoginResult;
import com.sofka.cotizador.domain.port.in.LoginUseCase;
import com.sofka.cotizador.infrastructure.adapter.in.web.dto.LoginRequest;
import com.sofka.cotizador.infrastructure.config.GlobalExceptionHandler;
import com.sofka.cotizador.infrastructure.config.security.JwtAuthFilter;
import com.sofka.cotizador.infrastructure.config.security.SecurityConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests de integracion para AuthController con @WebMvcTest.
 * HU-01: CRITERIO-1.1, CRITERIO-1.2.
 * HU-03: CRITERIO-3.2, CRITERIO-3.4.
 */
@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class, JwtAuthFilter.class, GlobalExceptionHandler.class})
@DisplayName("AuthController (@WebMvcTest)")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private LoginUseCase loginUseCase;

    @MockitoBean
    private com.sofka.cotizador.infrastructure.config.security.JwtService jwtService;

    // -------------------------------------------------------------------------
    // CRITERIO-1.1: login exitoso retorna HTTP 200 con token, role, expiresAt
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("POST /api/v1/auth/login: credenciales validas retorna 200 con token")
    void login_credencialesValidas_retorna200ConToken() throws Exception {
        // GIVEN
        LoginResult result = new LoginResult("jwt-token-valido", "EJECUTIVO_CUENTA",
                Instant.now().plusSeconds(28800));
        when(loginUseCase.execute(any(LoginCommand.class))).thenReturn(result);

        LoginRequest request = new LoginRequest("ejecutivo@ohs.com", "password123");

        // WHEN / THEN
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token-valido"))
                .andExpect(jsonPath("$.role").value("EJECUTIVO_CUENTA"))
                .andExpect(jsonPath("$.expiresAt").exists());
    }

    // -------------------------------------------------------------------------
    // CRITERIO-1.2: credenciales invalidas retorna HTTP 401
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("POST /api/v1/auth/login: credenciales invalidas retorna 401")
    void login_credencialesInvalidas_retorna401() throws Exception {
        // GIVEN
        when(loginUseCase.execute(any(LoginCommand.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales invalidas"));

        LoginRequest request = new LoginRequest("ejecutivo@ohs.com", "contrasena-incorrecta");

        // WHEN / THEN
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Credenciales invalidas"));
    }

    // -------------------------------------------------------------------------
    // CRITERIO-1.3: usuario inactivo retorna HTTP 403
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("POST /api/v1/auth/login: usuario inactivo retorna 403")
    void login_usuarioInactivo_retorna403() throws Exception {
        // GIVEN
        when(loginUseCase.execute(any(LoginCommand.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Usuario inactivo. Contacte al administrador."));

        LoginRequest request = new LoginRequest("inactivo@ohs.com", "password123");

        // WHEN / THEN
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Usuario inactivo. Contacte al administrador."));
    }

    // -------------------------------------------------------------------------
    // Validacion de request: body vacio retorna 422
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("POST /api/v1/auth/login: body vacio retorna 422 con errores de validacion")
    void login_bodyVacio_retorna422() throws Exception {
        // WHEN / THEN
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnprocessableEntity());
    }
}
