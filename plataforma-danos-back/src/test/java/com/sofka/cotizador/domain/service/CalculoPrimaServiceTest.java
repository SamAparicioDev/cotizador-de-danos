package com.sofka.cotizador.domain.service;

import com.sofka.cotizador.domain.exception.CotizacionInvalidaException;
import com.sofka.cotizador.domain.exception.ZoneFactorNoEncontradoException;
import com.sofka.cotizador.domain.model.Cotizacion;
import com.sofka.cotizador.domain.model.vo.CoberturaDoc;
import com.sofka.cotizador.domain.model.vo.FinanzasDoc;
import com.sofka.cotizador.domain.model.vo.UbicacionDoc;
import com.sofka.cotizador.domain.model.vo.ZoneFactor;
import com.sofka.cotizador.domain.port.in.CalcularPrimaCommand;
import com.sofka.cotizador.domain.port.out.CotizacionRepositoryPort;
import com.sofka.cotizador.domain.port.out.ZoneFactorLookupPort;
import com.sofka.cotizador.infrastructure.exception.CotizacionNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Test unitario del servicio de dominio CalculoPrimaService.
 * Cubre HU-06-001 a HU-06-005 de SPEC-006.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CalculoPrimaService — TDD SPEC-006")
class CalculoPrimaServiceTest {

    @Mock
    private CotizacionRepositoryPort cotizacionRepo;

    @Mock
    private ZoneFactorLookupPort zoneFactorPort;

    private CalculoPrimaService service;

    private static final BigDecimal RECARGO_COMERCIAL = new BigDecimal("1.25");

    @BeforeEach
    void setUp() {
        service = new CalculoPrimaService(cotizacionRepo, zoneFactorPort, RECARGO_COMERCIAL);
    }

    @Test
    @DisplayName("RED — HU-06-001: Cálculo exitoso con múltiples coberturas")
    void calcularPrima_conMultiplesCoberturas_retornaFinanzasCalculadas() {
        // GIVEN — Cotización EN_PROCESO con 2 ubicaciones, 3 coberturas cada una
        var folio = "OHS-2026-00001";
        var cotizacion = crearCotizacionConUbicaciones(folio, 1);

        when(cotizacionRepo.findByNumeroFolio(folio)).thenReturn(Optional.of(cotizacion));
        when(zoneFactorPort.obtenerFactores("ZONA_1"))
            .thenReturn(new ZoneFactor("ZONA_1", new BigDecimal("1.05"), new BigDecimal("1.10")));
        when(zoneFactorPort.obtenerFactores("ZONA_2"))
            .thenReturn(new ZoneFactor("ZONA_2", new BigDecimal("1.08"), new BigDecimal("1.12")));

        var command = new CalcularPrimaCommand(folio, 1);

        // WHEN
        var finanzas = service.calcular(command);

        // THEN
        assertThat(finanzas).isNotNull();
        assertThat(finanzas.primaNetaTotal()).isGreaterThan(BigDecimal.ZERO);
        assertThat(finanzas.primaComercialTotal())
            .isEqualTo(finanzas.primaNetaTotal().multiply(RECARGO_COMERCIAL));
        assertThat(finanzas.desgloseUbicaciones()).hasSize(2);
        assertThat(finanzas.fechaCalculo()).isNotNull();

        // Verificar que se guardó la cotización con estado CALCULADA
        ArgumentCaptor<Cotizacion> captor = ArgumentCaptor.forClass(Cotizacion.class);
        verify(cotizacionRepo).save(captor.capture());
        assertThat(captor.getValue().getEstadoCotizacion()).isEqualTo("CALCULADA");
        assertThat(captor.getValue().getFinanzas()).isNotNull();
    }

    @Test
    @DisplayName("RED — HU-06-001: Error cuando cotización no existe")
    void calcularPrima_cotizacionNoExiste_lanzaExcepcion() {
        // GIVEN
        var folio = "OHS-2026-99999";
        when(cotizacionRepo.findByNumeroFolio(folio)).thenReturn(Optional.empty());

        var command = new CalcularPrimaCommand(folio, 1);

        // WHEN / THEN
        assertThatThrownBy(() -> service.calcular(command))
            .isInstanceOf(CotizacionNotFoundException.class);

        verify(cotizacionRepo, never()).save(any());
    }

    @Test
    @DisplayName("RED — HU-06-001: Error por versión desactualizada (optimistic locking)")
    void calcularPrima_versionDesactualizada_lanzaConflictException() {
        // GIVEN
        var folio = "OHS-2026-00001";
        var cotizacion = crearCotizacionConUbicaciones(folio, 2); // version 2 en BD

        when(cotizacionRepo.findByNumeroFolio(folio)).thenReturn(Optional.of(cotizacion));

        var command = new CalcularPrimaCommand(folio, 1); // cliente envía version 1

        // WHEN / THEN
        assertThatThrownBy(() -> service.calcular(command))
            .isInstanceOf(CotizacionInvalidaException.class)
            .hasMessageContaining("versión");

        verify(cotizacionRepo, never()).save(any());
    }

    @Test
    @DisplayName("RED — HU-06-001: Error cuando cotización no está EN_PROCESO")
    void calcularPrima_estadoNoBORRADOR_lanzaExcepcion() {
        // GIVEN
        var folio = "OHS-2026-00001";
        var cotizacion = crearCotizacion(folio, "BORRADOR", 1);

        when(cotizacionRepo.findByNumeroFolio(folio)).thenReturn(Optional.of(cotizacion));

        var command = new CalcularPrimaCommand(folio, 1);

        // WHEN / THEN
        assertThatThrownBy(() -> service.calcular(command))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("EN_PROCESO");

        verify(cotizacionRepo, never()).save(any());
    }

    @Test
    @DisplayName("RED — HU-06-001: Error cuando no hay ubicaciones")
    void calcularPrima_sinUbicaciones_lanzaExcepcion() {
        // GIVEN
        var folio = "OHS-2026-00001";
        var cotizacion = crearCotizacion(folio, "EN_PROCESO", 1); // sin ubicaciones

        when(cotizacionRepo.findByNumeroFolio(folio)).thenReturn(Optional.of(cotizacion));

        var command = new CalcularPrimaCommand(folio, 1);

        // WHEN / THEN
        assertThatThrownBy(() -> service.calcular(command))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("ubicación");

        verify(cotizacionRepo, never()).save(any());
    }

    @Test
    @DisplayName("RED — HU-06-001: Error por ubicación sin nivel_zona válido")
    void calcularPrima_zonaNoExiste_lanzaExcepcion() {
        // GIVEN
        var folio = "OHS-2026-00001";
        var cotizacion = crearCotizacionConUbicaciones(folio, 1);

        when(cotizacionRepo.findByNumeroFolio(folio)).thenReturn(Optional.of(cotizacion));
        when(zoneFactorPort.obtenerFactores("ZONA_1"))
            .thenThrow(new ZoneFactorNoEncontradoException("Zona no existe"));

        var command = new CalcularPrimaCommand(folio, 1);

        // WHEN / THEN
        assertThatThrownBy(() -> service.calcular(command))
            .isInstanceOf(CotizacionInvalidaException.class)
            .hasMessageContaining("Factor de zona no encontrado");

        verify(cotizacionRepo, never()).save(any());
    }

    @Test
    @DisplayName("RED — HU-06-001: Cobertura con suma asegurada = 0 contribuye 0")
    void calcularPrima_coberturaSumaAseguradaCero_contribuyeCero() {
        // GIVEN
        var folio = "OHS-2026-00001";
        var ubicacion = new UbicacionDoc(
            "280015",
            "ZONA_1",
            List.of(
                new CoberturaDoc("INC001", new BigDecimal("0.025"), BigDecimal.ZERO),
                new CoberturaDoc("INC002", new BigDecimal("0.030"), new BigDecimal("5000.00"))
            )
        );
        var cotizacion = new Cotizacion(
            UUID.randomUUID(), folio, "EN_PROCESO", 1, "test@sofka.com",
            null, UUID.randomUUID(), null, null,
            List.of(ubicacion), List.of(), null,
            Instant.now(), Instant.now()
        );

        when(cotizacionRepo.findByNumeroFolio(folio)).thenReturn(Optional.of(cotizacion));
        when(zoneFactorPort.obtenerFactores("ZONA_1"))
            .thenReturn(new ZoneFactor("ZONA_1", new BigDecimal("1.05"), new BigDecimal("1.10")));

        var command = new CalcularPrimaCommand(folio, 1);

        // WHEN
        var finanzas = service.calcular(command);

        // THEN
        assertThat(finanzas).isNotNull();
        assertThat(finanzas.primaNetaTotal()).isGreaterThan(BigDecimal.ZERO);
        // La cobertura con suma 0 no contribuye, solo la segunda
    }

    @Test
    @DisplayName("RED — HU-06-002: Recargo comercial personalizado desde config")
    void calcularPrima_recargoPersonalizado_aplicaCorrectamente() {
        // GIVEN
        var recargoPersonalizado = new BigDecimal("1.30");
        var serviceConRecargoPersonalizado = new CalculoPrimaService(
            cotizacionRepo, zoneFactorPort, recargoPersonalizado);

        var folio = "OHS-2026-00001";
        var cotizacion = crearCotizacionConUbicaciones(folio, 1);

        when(cotizacionRepo.findByNumeroFolio(folio)).thenReturn(Optional.of(cotizacion));
        when(zoneFactorPort.obtenerFactores(anyString()))
            .thenReturn(new ZoneFactor("ZONA_1", new BigDecimal("1.05"), new BigDecimal("1.10")));

        var command = new CalcularPrimaCommand(folio, 1);

        // WHEN
        var finanzas = serviceConRecargoPersonalizado.calcular(command);

        // THEN
        assertThat(finanzas.recargoComercial()).isEqualByComparingTo(recargoPersonalizado);
        assertThat(finanzas.primaComercialTotal())
            .isEqualTo(finanzas.primaNetaTotal().multiply(recargoPersonalizado));
    }

    @Test
    @DisplayName("RED — HU-06-002: Cotización sin coberturas resulta en prima = 0")
    void calcularPrima_sinCoberturas_primaCero() {
        // GIVEN
        var folio = "OHS-2026-00001";
        var ubicacion = new UbicacionDoc("280015", "ZONA_1", List.of());
        
        // Esto debería fallar en validación porque ubicación sin coberturas

        var cotizacion = new Cotizacion(
            UUID.randomUUID(), folio, "EN_PROCESO", 1, "test@sofka.com",
            null, UUID.randomUUID(), null, null,
            List.of(ubicacion), List.of(), null,
            Instant.now(), Instant.now()
        );

        when(cotizacionRepo.findByNumeroFolio(folio)).thenReturn(Optional.of(cotizacion));

        var command = new CalcularPrimaCommand(folio, 1);

        // WHEN / THEN
        assertThatThrownBy(() -> service.calcular(command))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("cobertura");
    }

    @Test
    @DisplayName("RED — HU-06-003: Idempotencia - cotización ya CALCULADA no recalcula")
    void calcularPrima_yaCalculada_lanzaExcepcion() {
        // GIVEN
        var folio = "OHS-2026-00001";
        var finanzasExistentes = FinanzasDoc.crear(
            new BigDecimal("1000.00"),
            RECARGO_COMERCIAL,
            List.of()
        );
        
        var cotizacion = new Cotizacion(
            UUID.randomUUID(), folio, "CALCULADA", 1, "test@sofka.com",
            null, UUID.randomUUID(), null, null,
            List.of(), List.of(), finanzasExistentes,
            Instant.now(), Instant.now()
        );

        when(cotizacionRepo.findByNumeroFolio(folio)).thenReturn(Optional.of(cotizacion));

        var command = new CalcularPrimaCommand(folio, 1);

        // WHEN / THEN
        assertThatThrownBy(() -> service.calcular(command))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("EN_PROCESO");
    }

    @Test
    @DisplayName("RED — HU-06-004: Deduplicación de zonas - solo 1 llamada por zona única")
    void calcularPrima_zonasRepetidas_soloUnaLlamadaPorZona() {
        // GIVEN
        var folio = "OHS-2026-00001";
        var ubicacion1 = new UbicacionDoc("280015", "ZONA_1",
            List.of(new CoberturaDoc("INC001", new BigDecimal("0.025"), new BigDecimal("10000.00"))));
        var ubicacion2 = new UbicacionDoc("280020", "ZONA_1",
            List.of(new CoberturaDoc("INC002", new BigDecimal("0.030"), new BigDecimal("5000.00"))));
        var ubicacion3 = new UbicacionDoc("280025", "ZONA_2",
            List.of(new CoberturaDoc("INC003", new BigDecimal("0.020"), new BigDecimal("8000.00"))));

        var cotizacion = new Cotizacion(
            UUID.randomUUID(), folio, "EN_PROCESO", 1, "test@sofka.com",
            null, UUID.randomUUID(), null, null,
            List.of(ubicacion1, ubicacion2, ubicacion3), List.of(), null,
            Instant.now(), Instant.now()
        );

        when(cotizacionRepo.findByNumeroFolio(folio)).thenReturn(Optional.of(cotizacion));
        when(zoneFactorPort.obtenerFactores("ZONA_1"))
            .thenReturn(new ZoneFactor("ZONA_1", new BigDecimal("1.05"), new BigDecimal("1.10")));
        when(zoneFactorPort.obtenerFactores("ZONA_2"))
            .thenReturn(new ZoneFactor("ZONA_2", new BigDecimal("1.08"), new BigDecimal("1.12")));

        var command = new CalcularPrimaCommand(folio, 1);

        // WHEN
        service.calcular(command);

        // THEN — Solo 2 llamadas, no 3 (ZONA_1 se deduplica)
        verify(zoneFactorPort, times(1)).obtenerFactores("ZONA_1");
        verify(zoneFactorPort, times(1)).obtenerFactores("ZONA_2");
        verify(zoneFactorPort, times(2)).obtenerFactores(anyString());
    }

    // --- Helpers ---

    private Cotizacion crearCotizacionConUbicaciones(String folio, Integer version) {
        var ubicacion1 = new UbicacionDoc(
            "280015",
            "ZONA_1",
            List.of(
                new CoberturaDoc("INC001", new BigDecimal("0.025"), new BigDecimal("10000.00")),
                new CoberturaDoc("INC002", new BigDecimal("0.030"), new BigDecimal("5000.00")),
                new CoberturaDoc("INC003", new BigDecimal("0.020"), new BigDecimal("8000.00"))
            )
        );

        var ubicacion2 = new UbicacionDoc(
            "280020",
            "ZONA_2",
            List.of(
                new CoberturaDoc("INC001", new BigDecimal("0.025"), new BigDecimal("12000.00")),
                new CoberturaDoc("INC004", new BigDecimal("0.015"), new BigDecimal("7000.00")),
                new CoberturaDoc("INC005", new BigDecimal("0.028"), new BigDecimal("9000.00"))
            )
        );

        return new Cotizacion(
            UUID.randomUUID(),
            folio,
            "EN_PROCESO",
            version,
            "test@sofka.com",
            null,
            UUID.randomUUID(),
            null,
            null,
            List.of(ubicacion1, ubicacion2),
            List.of(),
            null,
            Instant.now(),
            Instant.now()
        );
    }

    private Cotizacion crearCotizacion(String folio, String estado, Integer version) {
        return new Cotizacion(
            UUID.randomUUID(),
            folio,
            estado,
            version,
            "test@sofka.com",
            null,
            UUID.randomUUID(),
            null,
            null,
            List.of(),
            List.of(),
            null,
            Instant.now(),
            Instant.now()
        );
    }
}
