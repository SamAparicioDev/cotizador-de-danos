package com.sofka.coreOhs.infrastructure.adapter.in.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sofka.coreOhs.domain.zipcode.model.ZipCode;
import com.sofka.coreOhs.domain.zipcode.port.in.CrearZipCodeUseCase;
import com.sofka.coreOhs.domain.zipcode.port.in.ObtenerZipCodeUseCase;
import com.sofka.coreOhs.infrastructure.adapter.in.web.dto.CrearZipCodeRequest;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * HU-07-002: Tests de integración del ZipCodeController.
 */
@WebMvcTest(ZipCodeController.class)
@Import({SecurityConfig.class, JwtAuthFilter.class, GlobalExceptionHandler.class})
class ZipCodeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CrearZipCodeUseCase crearZipCodeUseCase;

    @MockBean
    private ObtenerZipCodeUseCase obtenerZipCodeUseCase;

    @MockBean
    private JwtService jwtService;

    // =====================================================================
    // Escenario: Crear codigo postal con zona — 201 Created
    // =====================================================================
    @Test
    @DisplayName("POST /v1/zip-codes con ADMINISTRADOR retorna 201")
    void postZipCodes_conAdministrador_retorna201() throws Exception {
        // GIVEN
        var request = new CrearZipCodeRequest("280015", "A", "Centro", "Bogota", "Cundinamarca");
        ZipCode created = ZipCode.crear("280015", "A", "Centro", "Bogota", "Cundinamarca");
        String token = TestJwtHelper.generateToken("ADMINISTRADOR");

        when(jwtService.isExpired(any())).thenReturn(false);
        when(jwtService.isValid(any())).thenReturn(true);
        when(jwtService.extractRole(any())).thenReturn("ADMINISTRADOR");
        when(jwtService.extractSubject(any())).thenReturn("admin-user");
        when(crearZipCodeUseCase.crear(any())).thenReturn(created);

        // WHEN / THEN
        mockMvc.perform(post("/v1/zip-codes")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigoPostal").value("280015"))
                .andExpect(jsonPath("$.nivelZona").value("A"));
    }

    // =====================================================================
    // Escenario: Codigo postal invalido (5 digitos) retorna 422
    // =====================================================================
    @Test
    @DisplayName("POST /v1/zip-codes con codigo postal de 5 digitos retorna 422")
    void postZipCodes_conCodigoPostalDe5Digitos_retorna422() throws Exception {
        // GIVEN — La validacion @Pattern en el DTO rechaza antes del service
        var request = new CrearZipCodeRequest("12345", "A", "Centro", "Bogota", "Cundinamarca");
        String token = TestJwtHelper.generateToken("ADMINISTRADOR");

        when(jwtService.isExpired(any())).thenReturn(false);
        when(jwtService.isValid(any())).thenReturn(true);
        when(jwtService.extractRole(any())).thenReturn("ADMINISTRADOR");
        when(jwtService.extractSubject(any())).thenReturn("admin-user");

        // WHEN / THEN
        mockMvc.perform(post("/v1/zip-codes")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422));
    }

    // =====================================================================
    // Escenario: Buscar zona por codigo postal — 200
    // =====================================================================
    @Test
    @DisplayName("GET /v1/zip-codes/280015 retorna 200")
    void getZipCode_existente_retorna200() throws Exception {
        // GIVEN
        ZipCode zipCode = ZipCode.crear("280015", "A", "Centro", "Bogota", "Cundinamarca");
        String token = TestJwtHelper.generateToken("EJECUTIVO_CUENTA");

        when(jwtService.isExpired(any())).thenReturn(false);
        when(jwtService.isValid(any())).thenReturn(true);
        when(jwtService.extractRole(any())).thenReturn("EJECUTIVO_CUENTA");
        when(jwtService.extractSubject(any())).thenReturn("exec-user");
        when(obtenerZipCodeUseCase.obtenerPorCodigoPostal("280015")).thenReturn(zipCode);

        // WHEN / THEN
        mockMvc.perform(get("/v1/zip-codes/280015")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigoPostal").value("280015"))
                .andExpect(jsonPath("$.nivelZona").value("A"));
    }
}
