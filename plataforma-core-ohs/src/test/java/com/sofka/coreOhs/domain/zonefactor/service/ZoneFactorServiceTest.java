package com.sofka.coreOhs.domain.zonefactor.service;

import com.sofka.coreOhs.domain.zonefactor.exception.ZoneFactorNoEncontradoException;
import com.sofka.coreOhs.domain.zonefactor.model.ZoneFactor;
import com.sofka.coreOhs.domain.zonefactor.port.in.CrearZoneFactorUseCase.CrearZoneFactorCommand;
import com.sofka.coreOhs.domain.zonefactor.port.out.ZoneFactorRepositoryPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * HU-07-004: Gestionar factores de zona (TEV, FHM).
 */
@ExtendWith(MockitoExtension.class)
class ZoneFactorServiceTest {

    @Mock
    private ZoneFactorRepositoryPort zoneFactorRepository;

    @InjectMocks
    private ZoneFactorService zoneFactorService;

    // =====================================================================
    // Escenario: Crear factor de zona — GREEN path
    // =====================================================================
    @Test
    @DisplayName("crear_conFactoresPositivos_retornaZoneFactor")
    void crear_conFactoresPositivos_retornaZoneFactor() {
        // GIVEN
        var command = new CrearZoneFactorCommand("A", new BigDecimal("1.0"), new BigDecimal("0.85"));
        ZoneFactor saved = ZoneFactor.crear("A", new BigDecimal("1.0"), new BigDecimal("0.85"));
        when(zoneFactorRepository.save(any(ZoneFactor.class))).thenReturn(saved);

        // WHEN
        ZoneFactor result = zoneFactorService.crear(command);

        // THEN
        assertThat(result.getNivelZona()).isEqualTo("A");
        assertThat(result.getFactorTEV()).isEqualByComparingTo(new BigDecimal("1.0"));
        assertThat(result.getFactorFHM()).isEqualByComparingTo(new BigDecimal("0.85"));
    }

    // =====================================================================
    // Escenario: Error si factor <= 0
    // =====================================================================
    @Test
    @DisplayName("crear_conFactorTEVCero_lanzaIllegalArgumentException")
    void crear_conFactorTEVCero_lanzaIllegalArgumentException() {
        // GIVEN
        var command = new CrearZoneFactorCommand("B", BigDecimal.ZERO, new BigDecimal("0.85"));

        // WHEN / THEN
        assertThatThrownBy(() -> zoneFactorService.crear(command))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("factorTEV");
    }

    @Test
    @DisplayName("crear_conFactorFHMNegativo_lanzaIllegalArgumentException")
    void crear_conFactorFHMNegativo_lanzaIllegalArgumentException() {
        // GIVEN
        var command = new CrearZoneFactorCommand("C", new BigDecimal("1.0"), new BigDecimal("-0.5"));

        // WHEN / THEN
        assertThatThrownBy(() -> zoneFactorService.crear(command))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("factorFHM");
    }

    // =====================================================================
    // Escenario: Buscar factor de zona — encontrado
    // =====================================================================
    @Test
    @DisplayName("obtenerPorNivel_existente_retornaZoneFactor")
    void obtenerPorNivel_existente_retornaZoneFactor() {
        // GIVEN
        ZoneFactor factor = ZoneFactor.reconstituir("A", new BigDecimal("1.0"),
                new BigDecimal("0.85"), Instant.now());
        when(zoneFactorRepository.findByNivelZona("A")).thenReturn(Optional.of(factor));

        // WHEN
        ZoneFactor result = zoneFactorService.obtenerPorNivel("A");

        // THEN
        assertThat(result.getNivelZona()).isEqualTo("A");
        assertThat(result.getFactorTEV()).isEqualByComparingTo(new BigDecimal("1.0"));
    }

    // =====================================================================
    // Escenario: Zona no encontrada — 404
    // =====================================================================
    @Test
    @DisplayName("obtenerPorNivel_noExistente_lanzaZoneFactorNoEncontradoException")
    void obtenerPorNivel_noExistente_lanzaZoneFactorNoEncontradoException() {
        // GIVEN
        when(zoneFactorRepository.findByNivelZona("Z")).thenReturn(Optional.empty());

        // WHEN / THEN
        assertThatThrownBy(() -> zoneFactorService.obtenerPorNivel("Z"))
                .isInstanceOf(ZoneFactorNoEncontradoException.class)
                .hasMessageContaining("Z");
    }

    // =====================================================================
    // Escenario: Listar todos los factores de zona
    // =====================================================================
    @Test
    @DisplayName("listarTodos_retornaListaDeFactores")
    void listarTodos_retornaListaDeFactores() {
        // GIVEN
        var factores = List.of(
                ZoneFactor.crear("A", new BigDecimal("1.0"), new BigDecimal("0.85")),
                ZoneFactor.crear("B", new BigDecimal("1.1"), new BigDecimal("0.90"))
        );
        when(zoneFactorRepository.findAll()).thenReturn(factores);

        // WHEN
        var result = zoneFactorService.listarTodos();

        // THEN
        assertThat(result).hasSize(2);
    }

    // =====================================================================
    // Escenario: Actualizar factores de zona
    // =====================================================================
    @Test
    @DisplayName("actualizar_factorExistente_retornaFactorActualizado")
    void actualizar_factorExistente_retornaFactorActualizado() {
        // GIVEN
        ZoneFactor factor = ZoneFactor.reconstituir("A", new BigDecimal("1.0"),
                new BigDecimal("0.85"), Instant.now());
        when(zoneFactorRepository.findByNivelZona("A")).thenReturn(Optional.of(factor));
        when(zoneFactorRepository.save(any(ZoneFactor.class))).thenAnswer(inv -> inv.getArgument(0));

        // WHEN
        ZoneFactor result = zoneFactorService.actualizar("A", new BigDecimal("1.05"), new BigDecimal("0.82"));

        // THEN
        assertThat(result.getFactorTEV()).isEqualByComparingTo(new BigDecimal("1.05"));
        assertThat(result.getFactorFHM()).isEqualByComparingTo(new BigDecimal("0.82"));
    }
}
