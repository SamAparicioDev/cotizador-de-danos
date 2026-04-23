package com.sofka.cotizador.infrastructure.adapter.in.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sofka.cotizador.domain.model.Cotizacion;
import com.sofka.cotizador.domain.model.DatosAsegurado;
import com.sofka.cotizador.domain.model.vo.TipoIdentificacion;
import com.sofka.cotizador.domain.port.in.CalcularPrimaUseCase;
import com.sofka.cotizador.domain.port.in.CrearCotizacionUseCase;
import com.sofka.cotizador.domain.port.in.GuardarDatosGeneralesUseCase;
import com.sofka.cotizador.domain.port.out.CotizacionRepositoryPort;
import com.sofka.cotizador.infrastructure.adapter.in.web.dto.DatosGeneralesRequest;
import com.sofka.cotizador.infrastructure.config.GlobalExceptionHandler;
import com.sofka.cotizador.infrastructure.config.security.JwtAuthFilter;
import com.sofka.cotizador.infrastructure.config.security.JwtService;
import com.sofka.cotizador.infrastructure.config.security.SecurityConfig;
import com.sofka.cotizador.infrastructure.exception.CotizacionNotFoundException;
import com.sofka.cotizador.infrastructure.exception.CotizacionVersionConflictException;
import com.sofka.cotizador.infrastructure.exception.ServiceUnavailableException;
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

import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests de integracion de CotizacionController (@WebMvcTest).
 * Cubre el endpoint PATCH /api/v1/cotizaciones/{folio}/datos-generales.
 */
@WebMvcTest(CotizacionController.class)
@Import({SecurityConfig.class, JwtAuthFilter.class, GlobalExceptionHandler.class})
@DisplayName("CotizacionController — PATCH datos-generales")
class CotizacionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private GuardarDatosGeneralesUseCase guardarDatosGeneralesUseCase;

    @MockitoBean
    private CrearCotizacionUseCase crearCotizacionUseCase;

    @MockitoBean
    private CalcularPrimaUseCase calcularPrimaUseCase;

    @MockitoBean
    private CotizacionRepositoryPort cotizacionRepositoryPort;

    @MockitoBean
    private JwtService jwtService;

    private static final String FOLIO = "COT-000001";
    private static final String URL = "/api/v1/cotizaciones/" + FOLIO + "/datos-generales";
    private static final UUID AGENTE_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

    // ------- HELPERS -------

    private String tokenEjecutivo() {
        return "Bearer token-ejecutivo";
    }

    private void stubJwtValido(String role) {
        Claims claims = new DefaultClaims(Map.of(
                "sub", "ejecutivo@ohs.com",
                "role", role
        ));
        when(jwtService.validateAndExtract(anyString())).thenReturn(claims);
    }

    private DatosGeneralesRequest requestValido() {
        return new DatosGeneralesRequest(
                "Empresa de Pruebas SAS",
                "NIT",
                "900123456",
                "Calle 100 # 20-30 Bogota Colombia primer piso",
                AGENTE_ID,
                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(31),
                1
        );
    }

    private Cotizacion cotizacionActualizada() {
        DatosAsegurado datos = new DatosAsegurado(
                "Empresa de Pruebas SAS",
                TipoIdentificacion.NIT,
                "900123456",
                "Calle 100 # 20-30 Bogota Colombia primer piso"
        );
        return new Cotizacion(
                UUID.randomUUID(),
                FOLIO,
                "EN_PROCESO",
                2,
                "ejecutivo@ohs.com",
                datos,
                AGENTE_ID,
                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(31),
                null, null, null,
                Instant.now(),
                Instant.now()
        );
    }

    // -------------------------------------------------------------------------
    // Happy path — 200 con datos actualizados
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("PATCH datos-generales con datos validos retorna 200 y estado EN_PROCESO")
    void datosGenerales_datosValidos_retorna200() throws Exception {
        stubJwtValido("EJECUTIVO_CUENTA");
        when(guardarDatosGeneralesUseCase.ejecutar(any())).thenReturn(cotizacionActualizada());

        mockMvc.perform(patch(URL)
                        .header("Authorization", tokenEjecutivo())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estadoCotizacion").value("EN_PROCESO"))
                .andExpect(jsonPath("$.numeroFolio").value(FOLIO))
                .andExpect(jsonPath("$.version").value(2));
    }

    // -------------------------------------------------------------------------
    // Sin token — 401
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("PATCH datos-generales sin token retorna 401")
    void datosGenerales_sinToken_retorna401() throws Exception {
        mockMvc.perform(patch(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isUnauthorized());
    }

    // -------------------------------------------------------------------------
    // Folio no existe — 404
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("PATCH datos-generales folio inexistente retorna 404")
    void datosGenerales_folioNoExiste_retorna404() throws Exception {
        stubJwtValido("EJECUTIVO_CUENTA");
        when(guardarDatosGeneralesUseCase.ejecutar(any()))
                .thenThrow(new CotizacionNotFoundException(FOLIO));

        mockMvc.perform(patch(URL)
                        .header("Authorization", tokenEjecutivo())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").exists());
    }

    // -------------------------------------------------------------------------
    // Version mismatch — 409
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("PATCH datos-generales version mismatch retorna 409")
    void datosGenerales_versionMismatch_retorna409() throws Exception {
        stubJwtValido("EJECUTIVO_CUENTA");
        when(guardarDatosGeneralesUseCase.ejecutar(any()))
                .thenThrow(new CotizacionVersionConflictException(FOLIO, 2, 1));

        mockMvc.perform(patch(URL)
                        .header("Authorization", tokenEjecutivo())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").exists());
    }

    // -------------------------------------------------------------------------
    // NIT invalido — 400 (IllegalArgumentException del dominio)
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("PATCH datos-generales NIT invalido retorna 400")
    void datosGenerales_nitInvalido_retorna400() throws Exception {
        stubJwtValido("EJECUTIVO_CUENTA");
        when(guardarDatosGeneralesUseCase.ejecutar(any()))
                .thenThrow(new IllegalArgumentException("NIT debe tener exactamente 9 digitos numericos"));

        mockMvc.perform(patch(URL)
                        .header("Authorization", tokenEjecutivo())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("NIT debe tener exactamente 9 digitos numericos"));
    }

    // -------------------------------------------------------------------------
    // core-ohs no disponible — 503
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("PATCH datos-generales core-ohs no disponible retorna 503")
    void datosGenerales_coreOhsNoDisponible_retorna503() throws Exception {
        stubJwtValido("EJECUTIVO_CUENTA");
        when(guardarDatosGeneralesUseCase.ejecutar(any()))
                .thenThrow(new ServiceUnavailableException("plataforma-core-ohs",
                        new RuntimeException("Connection refused")));

        mockMvc.perform(patch(URL)
                        .header("Authorization", tokenEjecutivo())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.detail").exists());
    }

    // -------------------------------------------------------------------------
    // Body invalido (campos @NotBlank faltantes) — 422
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("PATCH datos-generales sin campos obligatorios retorna 422")
    void datosGenerales_bodySinCampos_retorna422() throws Exception {
        stubJwtValido("EJECUTIVO_CUENTA");

        mockMvc.perform(patch(URL)
                        .header("Authorization", tokenEjecutivo())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.errors").isArray());
    }
}
