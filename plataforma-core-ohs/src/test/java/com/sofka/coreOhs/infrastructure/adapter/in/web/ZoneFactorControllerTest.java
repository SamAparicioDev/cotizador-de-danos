package com.sofka.coreOhs.infrastructure.adapter.in.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sofka.coreOhs.domain.zonefactor.exception.ZoneFactorNoEncontradoException;
import com.sofka.coreOhs.domain.zonefactor.model.ZoneFactor;
import com.sofka.coreOhs.domain.zonefactor.port.in.CrearZoneFactorUseCase;
import com.sofka.coreOhs.domain.zonefactor.port.in.ObtenerZoneFactorUseCase;
import com.sofka.coreOhs.infrastructure.adapter.in.web.dto.ActualizarZoneFactorRequest;
import com.sofka.coreOhs.infrastructure.adapter.in.web.dto.CrearZoneFactorRequest;
import com.sofka.coreOhs.infrastructure.config.GlobalExceptionHandler;
import com.sofka.coreOhs.infrastructure.config.security.JwtAuthFilter;
import com.sofka.coreOhs.infrastructure.config.security.JwtService;
import com.sofka.coreOhs.infrastructure.config.security.SecurityConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * HU-07-004: Tests de integración del ZoneFactorController.
 * HU-07-005: Tests de seguridad JWT.
 */
@WebMvcTest(ZoneFactorController.class)
@Import({SecurityConfig.class, JwtAuthFilter.class, GlobalExceptionHandler.class})
class ZoneFactorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CrearZoneFactorUseCase crearZoneFactorUseCase;

    @MockBean
    private ObtenerZoneFactorUseCase obtenerZoneFactorUseCase;

    @MockBean
    private JwtService jwtService;

    // =====================================================================
    // Escenario: POST /v1/zone-factors con ADMINISTRADOR retorna 201
    // =====================================================================
    @Test
    @DisplayName("POST /v1/zone-factors con ADMINISTRADOR retorna 201")
    void postZoneFactors_conAdministrador_retorna201() throws Exception {
        // GIVEN
        var request = new CrearZoneFactorRequest("A", new BigDecimal("1.0"), new BigDecimal("0.85"));
        ZoneFactor created = ZoneFactor.crear("A", new BigDecimal("1.0"), new BigDecimal("0.85"));
        String token = TestJwtHelper.generateToken("ADMINISTRADOR");

        when(jwtService.isExpired(any())).thenReturn(false);
        when(jwtService.isValid(any())).thenReturn(true);
        when(jwtService.extractRole(any())).thenReturn("ADMINISTRADOR");
        when(jwtService.extractSubject(any())).thenReturn("admin-user");
        when(crearZoneFactorUseCase.crear(any())).thenReturn(created);

        // WHEN / THEN
        mockMvc.perform(post("/v1/zone-factors")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nivelZona").value("A"))
                .andExpect(jsonPath("$.factorTev").value(1.0));
    }

    // =====================================================================
    // Escenario: GET /v1/zone-factors/{nivelZona} retorna 200
    // =====================================================================
    @Test
    @DisplayName("GET /v1/zone-factors/A con EJECUTIVO_CUENTA retorna 200")
    void getZoneFactor_conEjecutivoCuenta_retorna200() throws Exception {
        // GIVEN
        ZoneFactor factor = ZoneFactor.reconstituir("A", new BigDecimal("1.0"),
                new BigDecimal("0.85"), Instant.now());
        String token = TestJwtHelper.generateToken("EJECUTIVO_CUENTA");

        when(jwtService.isExpired(any())).thenReturn(false);
        when(jwtService.isValid(any())).thenReturn(true);
        when(jwtService.extractRole(any())).thenReturn("EJECUTIVO_CUENTA");
        when(jwtService.extractSubject(any())).thenReturn("exec-user");
        when(obtenerZoneFactorUseCase.obtenerPorNivel("A")).thenReturn(factor);

        // WHEN / THEN
        mockMvc.perform(get("/v1/zone-factors/A")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nivelZona").value("A"))
                .andExpect(jsonPath("$.factorTev").exists())
                .andExpect(jsonPath("$.factorFhm").exists());
    }

    // =====================================================================
    // Escenario: GET /v1/zone-factors retorna List
    // =====================================================================
    @Test
    @DisplayName("GET /v1/zone-factors retorna lista completa")
    void getZoneFactors_retornaLista() throws Exception {
        // GIVEN
        var factores = List.of(
                ZoneFactor.crear("A", new BigDecimal("1.0"), new BigDecimal("0.85")),
                ZoneFactor.crear("B", new BigDecimal("1.1"), new BigDecimal("0.90"))
        );
        String token = TestJwtHelper.generateToken("EJECUTIVO_CUENTA");

        when(jwtService.isExpired(any())).thenReturn(false);
        when(jwtService.isValid(any())).thenReturn(true);
        when(jwtService.extractRole(any())).thenReturn("EJECUTIVO_CUENTA");
        when(jwtService.extractSubject(any())).thenReturn("exec-user");
        when(obtenerZoneFactorUseCase.listarTodos()).thenReturn(factores);

        // WHEN / THEN
        mockMvc.perform(get("/v1/zone-factors")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    // =====================================================================
    // Escenario: GET sin token retorna 401 Unauthorized
    // =====================================================================
    @Test
    @DisplayName("GET /v1/zone-factors sin token retorna 401")
    void getZoneFactors_sinToken_retorna401() throws Exception {
        // WHEN / THEN
        mockMvc.perform(get("/v1/zone-factors"))
                .andExpect(status().isUnauthorized());
    }

    // =====================================================================
    // Escenario: Zona no encontrada retorna 404
    // =====================================================================
    @Test
    @DisplayName("GET /v1/zone-factors/Z no existente retorna 404")
    void getZoneFactor_noExistente_retorna404() throws Exception {
        // GIVEN
        String token = TestJwtHelper.generateToken("EJECUTIVO_CUENTA");

        when(jwtService.isExpired(any())).thenReturn(false);
        when(jwtService.isValid(any())).thenReturn(true);
        when(jwtService.extractRole(any())).thenReturn("EJECUTIVO_CUENTA");
        when(jwtService.extractSubject(any())).thenReturn("exec-user");
        when(obtenerZoneFactorUseCase.obtenerPorNivel("Z"))
                .thenThrow(new ZoneFactorNoEncontradoException("Z"));

        // WHEN / THEN
        mockMvc.perform(get("/v1/zone-factors/Z")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    // =====================================================================
    // Escenario: PUT /v1/zone-factors/{nivelZona} con ADMINISTRADOR retorna 200
    // =====================================================================
    @Test
    @DisplayName("PUT /v1/zone-factors/A con ADMINISTRADOR retorna 200")
    void putZoneFactor_conAdministrador_retorna200() throws Exception {
        // GIVEN
        var request = new ActualizarZoneFactorRequest(new BigDecimal("1.05"), new BigDecimal("0.82"));
        ZoneFactor updated = ZoneFactor.reconstituir("A", new BigDecimal("1.05"),
                new BigDecimal("0.82"), Instant.now());
        String token = TestJwtHelper.generateToken("ADMINISTRADOR");

        when(jwtService.isExpired(any())).thenReturn(false);
        when(jwtService.isValid(any())).thenReturn(true);
        when(jwtService.extractRole(any())).thenReturn("ADMINISTRADOR");
        when(jwtService.extractSubject(any())).thenReturn("admin-user");
        when(obtenerZoneFactorUseCase.actualizar(any(), any(), any())).thenReturn(updated);

        // WHEN / THEN
        mockMvc.perform(put("/v1/zone-factors/A")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.factorTev").value(1.05));
    }

    // =====================================================================
    // Escenario: POST /v1/zone-factors con EJECUTIVO_CUENTA retorna 403
    // =====================================================================
    @Test
    @DisplayName("POST /v1/zone-factors con EJECUTIVO_CUENTA retorna 403")
    void postZoneFactors_conEjecutivoCuenta_retorna403() throws Exception {
        // GIVEN
        var request = new CrearZoneFactorRequest("B", new BigDecimal("1.0"), new BigDecimal("0.80"));
        String token = TestJwtHelper.generateToken("EJECUTIVO_CUENTA");

        when(jwtService.isExpired(any())).thenReturn(false);
        when(jwtService.isValid(any())).thenReturn(true);
        when(jwtService.extractRole(any())).thenReturn("EJECUTIVO_CUENTA");
        when(jwtService.extractSubject(any())).thenReturn("exec-user");

        // WHEN / THEN
        mockMvc.perform(post("/v1/zone-factors")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }
}
