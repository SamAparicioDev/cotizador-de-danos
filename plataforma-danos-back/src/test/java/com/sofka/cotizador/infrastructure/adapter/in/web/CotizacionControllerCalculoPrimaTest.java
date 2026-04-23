package com.sofka.cotizador.infrastructure.adapter.in.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sofka.cotizador.domain.exception.CotizacionInvalidaException;
import com.sofka.cotizador.domain.model.Cotizacion;
import com.sofka.cotizador.domain.model.vo.*;
import com.sofka.cotizador.domain.port.in.CalcularPrimaCommand;
import com.sofka.cotizador.domain.port.in.CalcularPrimaUseCase;
import com.sofka.cotizador.domain.port.in.CrearCotizacionUseCase;
import com.sofka.cotizador.domain.port.in.GuardarDatosGeneralesUseCase;
import com.sofka.cotizador.domain.port.out.CotizacionRepositoryPort;
import com.sofka.cotizador.infrastructure.adapter.in.web.dto.CalcularPrimaRequest;
import com.sofka.cotizador.infrastructure.config.GlobalExceptionHandler;
import com.sofka.cotizador.infrastructure.config.security.JwtAuthFilter;
import com.sofka.cotizador.infrastructure.config.security.JwtService;
import com.sofka.cotizador.infrastructure.config.security.SecurityConfig;
import com.sofka.cotizador.infrastructure.exception.CotizacionNotFoundException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.impl.DefaultClaims;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Test de integración para endpoints de cálculo de prima en CotizacionController.
 * Cubre HU-06-005 (GET /finanzas) y POST /calcular de SPEC-006.
 */
@WebMvcTest(CotizacionController.class)
@Import({SecurityConfig.class, JwtAuthFilter.class, GlobalExceptionHandler.class})
@DisplayName("CotizacionController - Endpoints de Cálculo de Prima")
class CotizacionControllerCalculoPrimaTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CalcularPrimaUseCase calcularPrimaUseCase;

    @MockitoBean
    private CotizacionRepositoryPort cotizacionRepositoryPort;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CrearCotizacionUseCase crearCotizacionUseCase;

    @MockitoBean
    private GuardarDatosGeneralesUseCase guardarDatosGeneralesUseCase;

    private String tokenEjecutivo() {
        return "Bearer token-ejecutivo";
    }

    private void stubJwtEjecutivo() {
        Claims claims = new DefaultClaims(Map.of(
                "sub", "ejecutivo@ohs.com",
                "role", "EJECUTIVO_CUENTA"
        ));
        when(jwtService.validateAndExtract(anyString())).thenReturn(claims);
    }

    @Test
    @DisplayName("POST /calcular - 200 OK con finanzas calculadas")
    void calcularPrima_success_returns200() throws Exception {
        // GIVEN
        stubJwtEjecutivo();
        var folio = "OHS-2026-00001";
        var request = new CalcularPrimaRequest(1);
        var finanzas = FinanzasDoc.crear(
            new BigDecimal("1000.00"),
            new BigDecimal("1.25"),
            List.of()
        );

        when(calcularPrimaUseCase.calcular(any(CalcularPrimaCommand.class)))
            .thenReturn(finanzas);

        // WHEN / THEN
        mockMvc.perform(post("/api/v1/cotizaciones/{folio}/calcular", folio)
                .header("Authorization", tokenEjecutivo())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.primaNetaTotal").value(1000.00))
            .andExpect(jsonPath("$.primaComercialTotal").value(1250.00))
            .andExpect(jsonPath("$.recargoComercial").value(1.25))
            .andExpect(jsonPath("$.fechaCalculo").exists());

        verify(calcularPrimaUseCase).calcular(argThat(cmd ->
            cmd.numeroFolio().equals(folio) && cmd.version() == 1));
    }

    @Test
    @DisplayName("POST /calcular - 422 cuando cotización no está EN_PROCESO")
    void calcularPrima_estadoInvalido_returns422() throws Exception {
        // GIVEN
        stubJwtEjecutivo();
        var folio = "OHS-2026-00001";
        var request = new CalcularPrimaRequest(1);

        when(calcularPrimaUseCase.calcular(any(CalcularPrimaCommand.class)))
            .thenThrow(new IllegalStateException("La cotización debe estar en estado EN_PROCESO"));

        // WHEN / THEN
        mockMvc.perform(post("/api/v1/cotizaciones/{folio}/calcular", folio)
                .header("Authorization", tokenEjecutivo())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.detail").value("La cotización debe estar en estado EN_PROCESO"));
    }

    @Test
    @DisplayName("POST /calcular - 422 cuando versión no coincide")
    void calcularPrima_versionConflict_returns422() throws Exception {
        // GIVEN
        stubJwtEjecutivo();
        var folio = "OHS-2026-00001";
        var request = new CalcularPrimaRequest(1);

        when(calcularPrimaUseCase.calcular(any(CalcularPrimaCommand.class)))
            .thenThrow(new CotizacionInvalidaException("Versión desactualizada. Se esperaba 2 pero se recibió 1"));

        // WHEN / THEN
        mockMvc.perform(post("/api/v1/cotizaciones/{folio}/calcular", folio)
                .header("Authorization", tokenEjecutivo())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.detail").value("Versión desactualizada. Se esperaba 2 pero se recibió 1"));
    }

    @Test
    @DisplayName("POST /calcular - 404 cuando cotización no existe")
    void calcularPrima_notFound_returns404() throws Exception {
        // GIVEN
        stubJwtEjecutivo();
        var folio = "OHS-2026-99999";
        var request = new CalcularPrimaRequest(1);

        when(calcularPrimaUseCase.calcular(any(CalcularPrimaCommand.class)))
            .thenThrow(new CotizacionNotFoundException(folio));

        // WHEN / THEN
        mockMvc.perform(post("/api/v1/cotizaciones/{folio}/calcular", folio)
                .header("Authorization", tokenEjecutivo())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.detail").value("Cotizacion no encontrada con folio: " + folio));
    }

    @Test
    @DisplayName("POST /calcular - 400 cuando version es null")
    void calcularPrima_versionNull_returns400() throws Exception {
        // GIVEN
        stubJwtEjecutivo();
        var folio = "OHS-2026-00001";
        var requestInvalido = "{\"version\": null}";

        // WHEN / THEN
        mockMvc.perform(post("/api/v1/cotizaciones/{folio}/calcular", folio)
                .header("Authorization", tokenEjecutivo())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestInvalido))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("GET /finanzas - 200 OK con desglose financiero")
    void obtenerFinanzas_calculada_returns200() throws Exception {
        // GIVEN
        stubJwtEjecutivo();
        var folio = "OHS-2026-00001";
        var finanzas = FinanzasDoc.crear(
            new BigDecimal("1500.00"),
            new BigDecimal("1.25"),
            List.of(
                new DesgloseUbicacionDoc("280015", new BigDecimal("800.00"),
                    List.of(new DesgloseCoberturDoc("INC001", new BigDecimal("0.025"),
                        new BigDecimal("10000.00"), new BigDecimal("250.00"))))
            )
        );

        var cotizacion = new Cotizacion(
            UUID.randomUUID(), folio, "CALCULADA", 1, "test@sofka.com",
            null, UUID.randomUUID(), null, null,
            List.of(), List.of(), finanzas,
            Instant.now(), Instant.now()
        );

        when(cotizacionRepositoryPort.findByNumeroFolio(folio))
            .thenReturn(Optional.of(cotizacion));

        // WHEN / THEN
        mockMvc.perform(get("/api/v1/cotizaciones/{folio}/finanzas", folio)
                .header("Authorization", tokenEjecutivo()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.primaNetaTotal").value(1500.00))
            .andExpect(jsonPath("$.primaComercialTotal").value(1875.00))
            .andExpect(jsonPath("$.desgloseUbicaciones[0].codigoPostal").value("280015"))
            .andExpect(jsonPath("$.desgloseUbicaciones[0].primaNeta").value(800.00));
    }

    @Test
    @DisplayName("GET /finanzas - 422 cuando cotización no ha sido calculada")
    void obtenerFinanzas_noCalculada_returns422() throws Exception {
        // GIVEN
        stubJwtEjecutivo();
        var folio = "OHS-2026-00001";
        var cotizacion = new Cotizacion(
            UUID.randomUUID(), folio, "EN_PROCESO", 1, "test@sofka.com",
            null, UUID.randomUUID(), null, null,
            List.of(), List.of(), null,
            Instant.now(), Instant.now()
        );

        when(cotizacionRepositoryPort.findByNumeroFolio(folio))
            .thenReturn(Optional.of(cotizacion));

        // WHEN / THEN
        mockMvc.perform(get("/api/v1/cotizaciones/{folio}/finanzas", folio)
                .header("Authorization", tokenEjecutivo()))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.detail").value(
                "La cotización no ha sido calculada aún. Use POST /cotizaciones/" + folio + "/calcular"));
    }

    @Test
    @DisplayName("GET /finanzas - 404 cuando cotización no existe")
    void obtenerFinanzas_notFound_returns404() throws Exception {
        // GIVEN
        stubJwtEjecutivo();
        var folio = "OHS-2026-99999";

        when(cotizacionRepositoryPort.findByNumeroFolio(folio))
            .thenReturn(Optional.empty());

        // WHEN / THEN
        mockMvc.perform(get("/api/v1/cotizaciones/{folio}/finanzas", folio)
                .header("Authorization", tokenEjecutivo()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.detail").value("Cotizacion no encontrada con folio: " + folio));
    }
}
