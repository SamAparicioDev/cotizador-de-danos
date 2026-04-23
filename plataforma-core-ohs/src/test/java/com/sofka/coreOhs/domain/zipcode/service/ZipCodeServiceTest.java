package com.sofka.coreOhs.domain.zipcode.service;

import com.sofka.coreOhs.domain.zipcode.exception.ZipCodeNoEncontradoException;
import com.sofka.coreOhs.domain.zipcode.model.ZipCode;
import com.sofka.coreOhs.domain.zipcode.port.in.CrearZipCodeUseCase.CrearZipCodeCommand;
import com.sofka.coreOhs.domain.zipcode.port.out.ZipCodeRepositoryPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * HU-07-002: Gestionar codigos postales y zonas geograficas.
 */
@ExtendWith(MockitoExtension.class)
class ZipCodeServiceTest {

    @Mock
    private ZipCodeRepositoryPort zipCodeRepository;

    @InjectMocks
    private ZipCodeService zipCodeService;

    // =====================================================================
    // Escenario: Crear codigo postal con zona — GREEN path
    // =====================================================================
    @Test
    @DisplayName("crear_conCodigoPostalValido_retornaZipCode")
    void crear_conCodigoPostalValido_retornaZipCode() {
        // GIVEN
        var command = new CrearZipCodeCommand(
                "280015", "A", "Centro", "Bogota", "Cundinamarca");
        ZipCode saved = ZipCode.crear("280015", "A", "Centro", "Bogota", "Cundinamarca");
        when(zipCodeRepository.save(any(ZipCode.class))).thenReturn(saved);

        // WHEN
        ZipCode result = zipCodeService.crear(command);

        // THEN
        assertThat(result.getCodigoPostal()).isEqualTo("280015");
        assertThat(result.getNivelZona()).isEqualTo("A");
    }

    // =====================================================================
    // Escenario: Codigo postal debe tener 6 digitos — ERROR path
    // =====================================================================
    @Test
    @DisplayName("crear_conCodigoPostalDe5Digitos_lanzaIllegalArgumentException")
    void crear_conCodigoPostalDe5Digitos_lanzaIllegalArgumentException() {
        // GIVEN
        var command = new CrearZipCodeCommand(
                "12345", "A", "Centro", "Bogota", "Cundinamarca");

        // WHEN / THEN
        // La validacion ocurre en el VO CodigoPostal dentro de ZipCode.crear()
        assertThatThrownBy(() -> zipCodeService.crear(command))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("6 digitos");
    }

    // =====================================================================
    // Escenario: Codigo postal con letras — ERROR path
    // =====================================================================
    @Test
    @DisplayName("crear_conCodigoPostalConLetras_lanzaIllegalArgumentException")
    void crear_conCodigoPostalConLetras_lanzaIllegalArgumentException() {
        // GIVEN
        var command = new CrearZipCodeCommand(
                "28001A", "A", "Centro", "Bogota", "Cundinamarca");

        // WHEN / THEN
        assertThatThrownBy(() -> zipCodeService.crear(command))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // =====================================================================
    // Escenario: Buscar zona por codigo postal — encontrado
    // =====================================================================
    @Test
    @DisplayName("obtenerPorCodigoPostal_existente_retornaZipCode")
    void obtenerPorCodigoPostal_existente_retornaZipCode() {
        // GIVEN
        ZipCode zipCode = ZipCode.crear("280015", "A", "Centro", "Bogota", "Cundinamarca");
        when(zipCodeRepository.findByCodigoPostal("280015")).thenReturn(Optional.of(zipCode));

        // WHEN
        ZipCode result = zipCodeService.obtenerPorCodigoPostal("280015");

        // THEN
        assertThat(result.getCodigoPostal()).isEqualTo("280015");
        assertThat(result.getNivelZona()).isEqualTo("A");
    }

    // =====================================================================
    // Escenario: Buscar codigo postal — no encontrado
    // =====================================================================
    @Test
    @DisplayName("obtenerPorCodigoPostal_noExistente_lanzaZipCodeNoEncontradoException")
    void obtenerPorCodigoPostal_noExistente_lanzaZipCodeNoEncontradoException() {
        // GIVEN
        when(zipCodeRepository.findByCodigoPostal("999999")).thenReturn(Optional.empty());

        // WHEN / THEN
        assertThatThrownBy(() -> zipCodeService.obtenerPorCodigoPostal("999999"))
                .isInstanceOf(ZipCodeNoEncontradoException.class);
    }

    // =====================================================================
    // Escenario: Listar codigos postales por zona con paginacion
    // =====================================================================
    @Test
    @DisplayName("listarPorNivelZona_retornaPaginaFiltrada")
    void listarPorNivelZona_retornaPaginaFiltrada() {
        // GIVEN
        var pageable = PageRequest.of(0, 20);
        var zipCodes = List.of(
                ZipCode.crear("280001", "A", "Col1", "Bogota", "Cundinamarca"),
                ZipCode.crear("280002", "A", "Col2", "Bogota", "Cundinamarca")
        );
        when(zipCodeRepository.findByNivelZona("A", pageable))
                .thenReturn(new PageImpl<>(zipCodes, pageable, 2));

        // WHEN
        var page = zipCodeService.listarPorNivelZona("A", pageable);

        // THEN
        assertThat(page.getContent()).hasSize(2);
        assertThat(page.getContent()).allMatch(z -> z.getNivelZona().equals("A"));
    }
}
