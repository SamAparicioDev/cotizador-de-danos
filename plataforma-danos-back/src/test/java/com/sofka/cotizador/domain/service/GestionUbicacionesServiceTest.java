package com.sofka.cotizador.domain.service;

import com.sofka.cotizador.domain.exception.UltimaUbicacionException;
import com.sofka.cotizador.domain.exception.ZipCodeNotFoundException;
import com.sofka.cotizador.domain.model.Cotizacion;
import com.sofka.cotizador.domain.model.Ubicacion;
import com.sofka.cotizador.domain.model.vo.EstadoUbicacion;
import com.sofka.cotizador.domain.model.vo.Giro;
import com.sofka.cotizador.domain.model.vo.Zona;
import com.sofka.cotizador.domain.port.in.GestionUbicacionesUseCase;
import com.sofka.cotizador.domain.port.out.CotizacionRepositoryPort;
import com.sofka.cotizador.domain.port.out.ZipCodeLookupPort;
import com.sofka.cotizador.infrastructure.exception.CotizacionVersionConflictException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GestionUbicacionesService — tests unitarios")
class GestionUbicacionesServiceTest {

    @Mock
    private CotizacionRepositoryPort cotizacionRepositoryPort;

    @Mock
    private ZipCodeLookupPort zipCodeLookupPort;

    @InjectMocks
    private GestionUbicacionesService service;

    private static final String FOLIO = "COT-000001";

    private Cotizacion buildCotizacion(String folio, String estado) {
        return new Cotizacion(
                UUID.randomUUID(),
                folio,
                estado,
                1,
                "usuario@test.com",
                null,
                null,
                LocalDate.now(),
                LocalDate.now().plusDays(30),
                Instant.now(),
                Instant.now(),
                null
        );
    }

    private Ubicacion buildUbicacion(String id) {
        return new Ubicacion(
                id,
                "Bodega principal",
                "110111",
                new Zona("CAT", "A"),
                "Chapinero",
                "Bogota",
                new Giro("Comercio", "RES01"),
                EstadoUbicacion.COMPLETA,
                Instant.now(),
                Instant.now()
        );
    }

    @Test
    @DisplayName("agregarUbicacion exitoso retorna cotizacion con ubicacion")
    void test_agregarUbicacion_exitoso_retornaCotizacionConUbicacion() {
        // GIVEN
        Cotizacion cotizacion = buildCotizacion(FOLIO, "BORRADOR");
        ZipCodeLookupPort.ZipCodeInfo zipInfo = new ZipCodeLookupPort.ZipCodeInfo(
                "110111", "CAT", "A", "Chapinero", "Bogota");

        when(cotizacionRepositoryPort.findByNumeroFolio(FOLIO)).thenReturn(Optional.of(cotizacion));
        when(zipCodeLookupPort.obtenerDatos("110111")).thenReturn(zipInfo);
        when(cotizacionRepositoryPort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        GestionUbicacionesUseCase.AgregarUbicacionCommand command =
                new GestionUbicacionesUseCase.AgregarUbicacionCommand(
                        FOLIO, "Bodega principal", "110111", "RES01", "Comercio");

        // WHEN
        Cotizacion result = service.agregarUbicacion(command);

        // THEN
        assertThat(result.getUbicaciones()).hasSize(1);
        assertThat(result.getUbicaciones().get(0).getCodigoPostal()).isEqualTo("110111");
    }

    @Test
    @DisplayName("agregarUbicacion con CP invalido lanza IllegalArgumentException")
    void test_agregarUbicacion_cpInvalido_lanzaIllegalArgument() {
        // GIVEN
        Cotizacion cotizacion = buildCotizacion(FOLIO, "BORRADOR");
        ZipCodeLookupPort.ZipCodeInfo zipInfo = new ZipCodeLookupPort.ZipCodeInfo(
                "ABC", "CAT", "A", "Chapinero", "Bogota");

        when(cotizacionRepositoryPort.findByNumeroFolio(FOLIO)).thenReturn(Optional.of(cotizacion));
        when(zipCodeLookupPort.obtenerDatos("ABC")).thenReturn(zipInfo);

        GestionUbicacionesUseCase.AgregarUbicacionCommand command =
                new GestionUbicacionesUseCase.AgregarUbicacionCommand(
                        FOLIO, "Bodega", "ABC", "RES01", "Comercio");

        // WHEN / THEN
        assertThatThrownBy(() -> service.agregarUbicacion(command))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Codigo postal debe tener exactamente 6 digitos");
    }

    @Test
    @DisplayName("agregarUbicacion con CP no encontrado lanza ZipCodeNotFoundException")
    void test_agregarUbicacion_zipCodeNotFound_lanzaZipCodeNotFoundException() {
        // GIVEN
        Cotizacion cotizacion = buildCotizacion(FOLIO, "BORRADOR");

        when(cotizacionRepositoryPort.findByNumeroFolio(FOLIO)).thenReturn(Optional.of(cotizacion));
        when(zipCodeLookupPort.obtenerDatos(anyString()))
                .thenThrow(new ZipCodeNotFoundException("999999"));

        GestionUbicacionesUseCase.AgregarUbicacionCommand command =
                new GestionUbicacionesUseCase.AgregarUbicacionCommand(
                        FOLIO, "Bodega", "999999", "RES01", "Comercio");

        // WHEN / THEN
        assertThatThrownBy(() -> service.agregarUbicacion(command))
                .isInstanceOf(ZipCodeNotFoundException.class);
    }

    @Test
    @DisplayName("actualizarUbicacion con version mismatch lanza CotizacionVersionConflictException")
    void test_actualizarUbicacion_versionMismatch_lanzaVersionConflictException() {
        // GIVEN
        Cotizacion cotizacion = buildCotizacion(FOLIO, "EN_PROCESO");
        cotizacion.agregarUbicacion(buildUbicacion("ub-001"));

        when(cotizacionRepositoryPort.findByNumeroFolio(FOLIO)).thenReturn(Optional.of(cotizacion));

        GestionUbicacionesUseCase.ActualizarUbicacionCommand command =
                new GestionUbicacionesUseCase.ActualizarUbicacionCommand(
                        FOLIO, "ub-001", "Nueva desc", "110111", "RES01", "Comercio", 99);

        // WHEN / THEN
        assertThatThrownBy(() -> service.actualizarUbicacion(command))
                .isInstanceOf(CotizacionVersionConflictException.class);
    }

    @Test
    @DisplayName("eliminarUbicacion con ultima ubicacion en proceso lanza UltimaUbicacionException")
    void test_eliminarUbicacion_ultimaEnProceso_lanzaUltimaUbicacionException() {
        // GIVEN
        Cotizacion cotizacion = buildCotizacion(FOLIO, "EN_PROCESO");
        cotizacion.agregarUbicacion(buildUbicacion("ub-001"));

        when(cotizacionRepositoryPort.findByNumeroFolio(FOLIO)).thenReturn(Optional.of(cotizacion));

        GestionUbicacionesUseCase.EliminarUbicacionCommand command =
                new GestionUbicacionesUseCase.EliminarUbicacionCommand(FOLIO, "ub-001", null);

        // WHEN / THEN
        assertThatThrownBy(() -> service.eliminarUbicacion(command))
                .isInstanceOf(UltimaUbicacionException.class);
    }

    @Test
    @DisplayName("eliminarUbicacion en BORRADOR con una ubicacion es permitido")
    void test_eliminarUbicacion_enBorrador_permitido() {
        // GIVEN
        Cotizacion cotizacion = buildCotizacion(FOLIO, "BORRADOR");
        cotizacion.agregarUbicacion(buildUbicacion("ub-001"));

        when(cotizacionRepositoryPort.findByNumeroFolio(FOLIO)).thenReturn(Optional.of(cotizacion));
        when(cotizacionRepositoryPort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        GestionUbicacionesUseCase.EliminarUbicacionCommand command =
                new GestionUbicacionesUseCase.EliminarUbicacionCommand(FOLIO, "ub-001", null);

        // WHEN
        Cotizacion result = service.eliminarUbicacion(command);

        // THEN
        assertThat(result.getUbicaciones()).isEmpty();
    }
}
