package com.sofka.coreOhs.domain.firetariff.service;

import com.sofka.coreOhs.domain.firetariff.exception.FireTariffNoEncontradaException;
import com.sofka.coreOhs.domain.firetariff.model.FireTariff;
import com.sofka.coreOhs.domain.firetariff.port.in.CrearFireTariffUseCase.CrearFireTariffCommand;
import com.sofka.coreOhs.domain.firetariff.port.out.FireTariffRepositoryPort;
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
 * HU-07-003: Gestionar tarifas de incendio.
 */
@ExtendWith(MockitoExtension.class)
class FireTariffServiceTest {

    @Mock
    private FireTariffRepositoryPort fireTariffRepository;

    @InjectMocks
    private FireTariffService fireTariffService;

    // =====================================================================
    // Escenario: Crear tarifa con tasa_base > 0 — GREEN path
    // =====================================================================
    @Test
    @DisplayName("crear_conTasaBasePositiva_retornaFireTariff")
    void crear_conTasaBasePositiva_retornaFireTariff() {
        // GIVEN
        var command = new CrearFireTariffCommand("REST01", new BigDecimal("0.025"), "Riesgo Especial 1");
        FireTariff saved = FireTariff.crear("REST01", new BigDecimal("0.025"), "Riesgo Especial 1");
        when(fireTariffRepository.save(any(FireTariff.class))).thenReturn(saved);

        // WHEN
        FireTariff result = fireTariffService.crear(command);

        // THEN
        assertThat(result.getClaveIncendio()).isEqualTo("REST01");
        assertThat(result.getTasaBase()).isEqualByComparingTo(new BigDecimal("0.025"));
    }

    // =====================================================================
    // Escenario: Error si tasa_base <= 0
    // =====================================================================
    @Test
    @DisplayName("crear_conTasaBaseCero_lanzaIllegalArgumentException")
    void crear_conTasaBaseCero_lanzaIllegalArgumentException() {
        // GIVEN
        var command = new CrearFireTariffCommand("BAD01", BigDecimal.ZERO, "Invalida");

        // WHEN / THEN
        assertThatThrownBy(() -> fireTariffService.crear(command))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("mayor que 0");
    }

    @Test
    @DisplayName("crear_conTasaBaseNegativa_lanzaIllegalArgumentException")
    void crear_conTasaBaseNegativa_lanzaIllegalArgumentException() {
        // GIVEN
        var command = new CrearFireTariffCommand("BAD02", new BigDecimal("-0.001"), "Negativa");

        // WHEN / THEN
        assertThatThrownBy(() -> fireTariffService.crear(command))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // =====================================================================
    // Escenario: Actualizar tasa base
    // =====================================================================
    @Test
    @DisplayName("actualizarTasa_tarifaExistente_retornaTarifaActualizada")
    void actualizarTasa_tarifaExistente_retornaTarifaActualizada() {
        // GIVEN
        FireTariff tariff = FireTariff.reconstituir("REST01", new BigDecimal("0.025"),
                "Riesgo Especial 1", Instant.now());
        when(fireTariffRepository.findByClaveIncendio("REST01")).thenReturn(Optional.of(tariff));
        when(fireTariffRepository.save(any(FireTariff.class))).thenAnswer(inv -> inv.getArgument(0));

        // WHEN
        FireTariff result = fireTariffService.actualizarTasa("REST01", new BigDecimal("0.030"), "Actualizada");

        // THEN
        assertThat(result.getTasaBase()).isEqualByComparingTo(new BigDecimal("0.030"));
    }

    // =====================================================================
    // Escenario: Listar todas las tarifas
    // =====================================================================
    @Test
    @DisplayName("listarTodos_retornaListaDeTarifas")
    void listarTodos_retornaListaDeTarifas() {
        // GIVEN
        var tarifas = List.of(
                FireTariff.crear("REST01", new BigDecimal("0.025"), "Riesgo 1"),
                FireTariff.crear("REST02", new BigDecimal("0.030"), "Riesgo 2")
        );
        when(fireTariffRepository.findAll()).thenReturn(tarifas);

        // WHEN
        var result = fireTariffService.listarTodos();

        // THEN
        assertThat(result).hasSize(2);
    }

    // =====================================================================
    // Escenario: Buscar tarifa no existente — 404
    // =====================================================================
    @Test
    @DisplayName("obtenerPorClave_noExistente_lanzaFireTariffNoEncontradaException")
    void obtenerPorClave_noExistente_lanzaFireTariffNoEncontradaException() {
        // GIVEN
        when(fireTariffRepository.findByClaveIncendio("NOEXISTE")).thenReturn(Optional.empty());

        // WHEN / THEN
        assertThatThrownBy(() -> fireTariffService.obtenerPorClave("NOEXISTE"))
                .isInstanceOf(FireTariffNoEncontradaException.class);
    }
}
