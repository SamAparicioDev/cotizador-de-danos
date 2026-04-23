package com.sofka.coreOhs.infrastructure.adapter.in.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sofka.coreOhs.domain.firetariff.model.FireTariff;
import com.sofka.coreOhs.domain.firetariff.port.in.CrearFireTariffUseCase;
import com.sofka.coreOhs.domain.firetariff.port.in.ObtenerFireTariffUseCase;
import com.sofka.coreOhs.infrastructure.adapter.in.web.dto.ActualizarFireTariffRequest;
import com.sofka.coreOhs.infrastructure.adapter.in.web.dto.CrearFireTariffRequest;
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
 * HU-07-003: Tests de integración del FireTariffController.
 */
@WebMvcTest(FireTariffController.class)
@Import({SecurityConfig.class, JwtAuthFilter.class, GlobalExceptionHandler.class})
class FireTariffControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CrearFireTariffUseCase crearFireTariffUseCase;

    @MockBean
    private ObtenerFireTariffUseCase obtenerFireTariffUseCase;

    @MockBean
    private JwtService jwtService;

    // =====================================================================
    // Escenario: Crear tarifa de incendio — 201 Created
    // =====================================================================
    @Test
    @DisplayName("POST /v1/tariffs/fire con ADMINISTRADOR retorna 201")
    void postFireTariff_conAdministrador_retorna201() throws Exception {
        // GIVEN
        var request = new CrearFireTariffRequest("REST01", new BigDecimal("0.025"), "Riesgo Especial 1");
        FireTariff created = FireTariff.crear("REST01", new BigDecimal("0.025"), "Riesgo Especial 1");
        String token = TestJwtHelper.generateToken("ADMINISTRADOR");

        when(jwtService.isExpired(any())).thenReturn(false);
        when(jwtService.isValid(any())).thenReturn(true);
        when(jwtService.extractRole(any())).thenReturn("ADMINISTRADOR");
        when(jwtService.extractSubject(any())).thenReturn("admin-user");
        when(crearFireTariffUseCase.crear(any())).thenReturn(created);

        // WHEN / THEN
        mockMvc.perform(post("/v1/tariffs/fire")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.claveIncendio").value("REST01"));
    }

    // =====================================================================
    // Escenario: Listar tarifas de incendio — 200 con List
    // =====================================================================
    @Test
    @DisplayName("GET /v1/tariffs/fire retorna lista")
    void getFireTariffs_retornaLista() throws Exception {
        // GIVEN
        var tarifas = List.of(
                FireTariff.crear("REST01", new BigDecimal("0.025"), "Riesgo 1"),
                FireTariff.crear("REST02", new BigDecimal("0.030"), "Riesgo 2")
        );
        String token = TestJwtHelper.generateToken("EJECUTIVO_CUENTA");

        when(jwtService.isExpired(any())).thenReturn(false);
        when(jwtService.isValid(any())).thenReturn(true);
        when(jwtService.extractRole(any())).thenReturn("EJECUTIVO_CUENTA");
        when(jwtService.extractSubject(any())).thenReturn("exec-user");
        when(obtenerFireTariffUseCase.listarTodos()).thenReturn(tarifas);

        // WHEN / THEN
        mockMvc.perform(get("/v1/tariffs/fire")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    // =====================================================================
    // Escenario: Buscar tarifa por clave — 200
    // =====================================================================
    @Test
    @DisplayName("GET /v1/tariffs/fire/REST01 retorna 200")
    void getFireTariff_porClave_retorna200() throws Exception {
        // GIVEN
        FireTariff tariff = FireTariff.reconstituir("REST01", new BigDecimal("0.025"),
                "Riesgo Especial 1", Instant.now());
        String token = TestJwtHelper.generateToken("EJECUTIVO_CUENTA");

        when(jwtService.isExpired(any())).thenReturn(false);
        when(jwtService.isValid(any())).thenReturn(true);
        when(jwtService.extractRole(any())).thenReturn("EJECUTIVO_CUENTA");
        when(jwtService.extractSubject(any())).thenReturn("exec-user");
        when(obtenerFireTariffUseCase.obtenerPorClave("REST01")).thenReturn(tariff);

        // WHEN / THEN
        mockMvc.perform(get("/v1/tariffs/fire/REST01")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.claveIncendio").value("REST01"))
                .andExpect(jsonPath("$.tasaBase").exists())
                .andExpect(jsonPath("$.updatedAt").exists());
    }

    // =====================================================================
    // Escenario: Actualizar tasa base — 200
    // =====================================================================
    @Test
    @DisplayName("PUT /v1/tariffs/fire/REST01 con ADMINISTRADOR retorna 200")
    void putFireTariff_conAdministrador_retorna200() throws Exception {
        // GIVEN
        var request = new ActualizarFireTariffRequest(new BigDecimal("0.030"), "Actualizada");
        FireTariff updated = FireTariff.reconstituir("REST01", new BigDecimal("0.030"),
                "Actualizada", Instant.now());
        String token = TestJwtHelper.generateToken("ADMINISTRADOR");

        when(jwtService.isExpired(any())).thenReturn(false);
        when(jwtService.isValid(any())).thenReturn(true);
        when(jwtService.extractRole(any())).thenReturn("ADMINISTRADOR");
        when(jwtService.extractSubject(any())).thenReturn("admin-user");
        when(obtenerFireTariffUseCase.actualizarTasa(any(), any(), any())).thenReturn(updated);

        // WHEN / THEN
        mockMvc.perform(put("/v1/tariffs/fire/REST01")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tasaBase").value(0.030));
    }
}
