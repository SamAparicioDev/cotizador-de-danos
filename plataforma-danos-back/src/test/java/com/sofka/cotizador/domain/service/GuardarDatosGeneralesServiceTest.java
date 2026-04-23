package com.sofka.cotizador.domain.service;

import com.sofka.cotizador.domain.model.Cotizacion;
import com.sofka.cotizador.domain.model.vo.TipoIdentificacion;
import com.sofka.cotizador.domain.port.in.GuardarDatosGeneralesCommand;
import com.sofka.cotizador.domain.port.out.AgentesClientPort;
import com.sofka.cotizador.domain.port.out.CotizacionRepositoryPort;
import com.sofka.cotizador.infrastructure.exception.AgentNotFoundException;
import com.sofka.cotizador.infrastructure.exception.CotizacionNotFoundException;
import com.sofka.cotizador.infrastructure.exception.CotizacionVersionConflictException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GuardarDatosGeneralesService — validaciones de dominio")
class GuardarDatosGeneralesServiceTest {

    @Mock
    private CotizacionRepositoryPort cotizacionRepository;

    @Mock
    private AgentesClientPort agentesClient;

    private GuardarDatosGeneralesService service;

    private static final UUID AGENTE_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final String FOLIO = "COT-000001";
    private static final LocalDate HOY = LocalDate.now();
    private static final LocalDate FECHA_INICIO = HOY.plusDays(1);
    private static final LocalDate FECHA_FIN = HOY.plusDays(31);

    @BeforeEach
    void setUp() {
        service = new GuardarDatosGeneralesService(cotizacionRepository, agentesClient);
    }

    // --- HELPERS ---

    private Cotizacion cotizacionEnBorrador(int version) {
        return new Cotizacion(
                UUID.randomUUID(),
                FOLIO,
                "BORRADOR",
                version,
                "usuario-anterior",
                null, null, null, null,
                null, null, null,
                java.time.Instant.now(),
                java.time.Instant.now()
        );
    }

    private GuardarDatosGeneralesCommand commandNit(String nit) {
        return new GuardarDatosGeneralesCommand(
                FOLIO,
                "Empresa de Pruebas SAS",
                TipoIdentificacion.NIT,
                nit,
                "Calle 100 # 20-30 Bogota Colombia primer piso",
                AGENTE_ID,
                FECHA_INICIO,
                FECHA_FIN,
                1,
                "ejecutivo@ohs.com"
        );
    }

    private GuardarDatosGeneralesCommand commandCedula(String cedula) {
        return new GuardarDatosGeneralesCommand(
                FOLIO,
                "Juan Carlos Lopez",
                TipoIdentificacion.CEDULA,
                cedula,
                "Calle 100 # 20-30 Bogota Colombia primer piso",
                AGENTE_ID,
                FECHA_INICIO,
                FECHA_FIN,
                1,
                "ejecutivo@ohs.com"
        );
    }

    // --- HAPPY PATHS ---

    @Test
    @DisplayName("happy path NIT valido — estado transiciona a EN_PROCESO y version incrementa en 1")
    void cuandoNitValido_retornaEnProceso_versionMas1() {
        Cotizacion cotizacion = cotizacionEnBorrador(1);
        when(cotizacionRepository.findByNumeroFolio(FOLIO)).thenReturn(Optional.of(cotizacion));
        when(agentesClient.existeAgente(AGENTE_ID)).thenReturn(true);
        when(cotizacionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Cotizacion resultado = service.ejecutar(commandNit("900123456"));

        assertThat(resultado.getEstadoCotizacion()).isEqualTo("EN_PROCESO");
        assertThat(resultado.getVersion()).isEqualTo(2);
        assertThat(resultado.getDatosAsegurado().tipoIdentificacion()).isEqualTo(TipoIdentificacion.NIT);
        assertThat(resultado.getDatosAsegurado().numeroIdentificacion()).isEqualTo("900123456");
    }

    @Test
    @DisplayName("happy path CEDULA valida (10 digitos) — estado EN_PROCESO, version +1")
    void cuandoCedulaValidaDeciDigitos_retornaEnProceso() {
        Cotizacion cotizacion = cotizacionEnBorrador(1);
        when(cotizacionRepository.findByNumeroFolio(FOLIO)).thenReturn(Optional.of(cotizacion));
        when(agentesClient.existeAgente(AGENTE_ID)).thenReturn(true);
        when(cotizacionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Cotizacion resultado = service.ejecutar(commandCedula("1234567890"));

        assertThat(resultado.getEstadoCotizacion()).isEqualTo("EN_PROCESO");
        assertThat(resultado.getVersion()).isEqualTo(2);
        assertThat(resultado.getDatosAsegurado().numeroIdentificacion()).isEqualTo("1234567890");
    }

    // --- VALIDACIONES NIT ---

    @Test
    @DisplayName("NIT de 8 digitos — lanza IllegalArgumentException")
    void cuandoNitTiene8Digitos_lanzaIllegalArgument() {
        Cotizacion cotizacion = cotizacionEnBorrador(1);
        when(cotizacionRepository.findByNumeroFolio(FOLIO)).thenReturn(Optional.of(cotizacion));

        assertThatThrownBy(() -> service.ejecutar(commandNit("12345678")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("NIT debe tener exactamente 9 digitos");

        verify(cotizacionRepository, never()).save(any());
    }

    @Test
    @DisplayName("NIT de 10 digitos — lanza IllegalArgumentException")
    void cuandoNitTiene10Digitos_lanzaIllegalArgument() {
        Cotizacion cotizacion = cotizacionEnBorrador(1);
        when(cotizacionRepository.findByNumeroFolio(FOLIO)).thenReturn(Optional.of(cotizacion));

        assertThatThrownBy(() -> service.ejecutar(commandNit("1234567890")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("NIT debe tener exactamente 9 digitos");
    }

    // --- VALIDACIONES CEDULA ---

    @Test
    @DisplayName("Cedula de 7 digitos — lanza IllegalArgumentException")
    void cuandoCedulaTiene7Digitos_lanzaIllegalArgument() {
        Cotizacion cotizacion = cotizacionEnBorrador(1);
        when(cotizacionRepository.findByNumeroFolio(FOLIO)).thenReturn(Optional.of(cotizacion));

        assertThatThrownBy(() -> service.ejecutar(commandCedula("1234567")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Cedula debe tener entre 8 y 10 digitos");

        verify(cotizacionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Cedula de 11 digitos — lanza IllegalArgumentException")
    void cuandoCedulaTiene11Digitos_lanzaIllegalArgument() {
        Cotizacion cotizacion = cotizacionEnBorrador(1);
        when(cotizacionRepository.findByNumeroFolio(FOLIO)).thenReturn(Optional.of(cotizacion));

        assertThatThrownBy(() -> service.ejecutar(commandCedula("12345678901")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Cedula debe tener entre 8 y 10 digitos");
    }

    // --- VALIDACIONES FECHA ---

    @Test
    @DisplayName("fechaInicio en el pasado — lanza IllegalArgumentException")
    void cuandoFechaInicioEsPasada_lanzaIllegalArgument() {
        Cotizacion cotizacion = cotizacionEnBorrador(1);
        when(cotizacionRepository.findByNumeroFolio(FOLIO)).thenReturn(Optional.of(cotizacion));

        GuardarDatosGeneralesCommand command = new GuardarDatosGeneralesCommand(
                FOLIO, "Empresa SAS", TipoIdentificacion.NIT, "900123456",
                "Calle 100 # 20-30 Bogota Colombia primer piso",
                AGENTE_ID,
                HOY.minusDays(1),
                HOY.plusDays(31),
                1, "ejecutivo@ohs.com"
        );

        assertThatThrownBy(() -> service.ejecutar(command))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("fecha de inicio de vigencia no puede ser una fecha pasada");

        verify(cotizacionRepository, never()).save(any());
    }

    @Test
    @DisplayName("vigencia de 15 dias — lanza IllegalArgumentException")
    void cuandoVigenciaEs15Dias_lanzaIllegalArgument() {
        Cotizacion cotizacion = cotizacionEnBorrador(1);
        when(cotizacionRepository.findByNumeroFolio(FOLIO)).thenReturn(Optional.of(cotizacion));

        GuardarDatosGeneralesCommand command = new GuardarDatosGeneralesCommand(
                FOLIO, "Empresa SAS", TipoIdentificacion.NIT, "900123456",
                "Calle 100 # 20-30 Bogota Colombia primer piso",
                AGENTE_ID,
                FECHA_INICIO,
                FECHA_INICIO.plusDays(15),
                1, "ejecutivo@ohs.com"
        );

        assertThatThrownBy(() -> service.ejecutar(command))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("minimo 30 dias");

        verify(cotizacionRepository, never()).save(any());
    }

    // --- VALIDACIONES AGENTE ---

    @Test
    @DisplayName("agenteId no existe en core-ohs — lanza AgentNotFoundException")
    void cuandoAgenteNoExiste_lanzaAgentNotFound() {
        Cotizacion cotizacion = cotizacionEnBorrador(1);
        when(cotizacionRepository.findByNumeroFolio(FOLIO)).thenReturn(Optional.of(cotizacion));
        when(agentesClient.existeAgente(AGENTE_ID)).thenReturn(false);

        assertThatThrownBy(() -> service.ejecutar(commandNit("900123456")))
                .isInstanceOf(AgentNotFoundException.class);

        verify(cotizacionRepository, never()).save(any());
    }

    // --- VALIDACIONES VERSION ---

    @Test
    @DisplayName("version del command no coincide con la persistida — lanza CotizacionVersionConflictException")
    void cuandoVersionMismatch_lanzaConflict() {
        Cotizacion cotizacion = cotizacionEnBorrador(2);
        when(cotizacionRepository.findByNumeroFolio(FOLIO)).thenReturn(Optional.of(cotizacion));

        GuardarDatosGeneralesCommand command = commandNit("900123456");
        // command.version = 1, cotizacion.version = 2 → conflicto

        assertThatThrownBy(() -> service.ejecutar(command))
                .isInstanceOf(CotizacionVersionConflictException.class);

        verify(cotizacionRepository, never()).save(any());
    }

    // --- VALIDACION FOLIO NO EXISTE ---

    @Test
    @DisplayName("folio no existe en BD — lanza CotizacionNotFoundException")
    void cuandoFolioNoExiste_lanzaNotFound() {
        when(cotizacionRepository.findByNumeroFolio(FOLIO)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.ejecutar(commandNit("900123456")))
                .isInstanceOf(CotizacionNotFoundException.class);

        verify(cotizacionRepository, never()).save(any());
    }

    // --- NORMALIZACION ---

    @Test
    @DisplayName("numeroIdentificacion con espacios y guion — se normaliza a solo digitos")
    void cuandoNitConEspaciosYGuion_seNormaliza() {
        Cotizacion cotizacion = cotizacionEnBorrador(1);
        when(cotizacionRepository.findByNumeroFolio(FOLIO)).thenReturn(Optional.of(cotizacion));
        when(agentesClient.existeAgente(AGENTE_ID)).thenReturn(true);
        when(cotizacionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        GuardarDatosGeneralesCommand command = new GuardarDatosGeneralesCommand(
                FOLIO, "Empresa SAS", TipoIdentificacion.NIT,
                "900 123-456",  // con espacios y guion
                "Calle 100 # 20-30 Bogota Colombia primer piso",
                AGENTE_ID, FECHA_INICIO, FECHA_FIN, 1, "ejecutivo@ohs.com"
        );

        Cotizacion resultado = service.ejecutar(command);

        assertThat(resultado.getDatosAsegurado().numeroIdentificacion()).isEqualTo("900123456");
    }
}
