package com.sofka.cotizador.domain.service;

import com.sofka.cotizador.domain.model.Cotizacion;
import com.sofka.cotizador.domain.model.DatosAsegurado;
import com.sofka.cotizador.domain.model.Vigencia;
import com.sofka.cotizador.domain.model.vo.CedulaCiudadania;
import com.sofka.cotizador.domain.model.vo.NIT;
import com.sofka.cotizador.domain.model.vo.TipoIdentificacion;
import com.sofka.cotizador.domain.port.in.GuardarDatosGeneralesCommand;
import com.sofka.cotizador.domain.port.in.GuardarDatosGeneralesUseCase;
import com.sofka.cotizador.domain.port.out.AgentesClientPort;
import com.sofka.cotizador.domain.port.out.CotizacionRepositoryPort;
import com.sofka.cotizador.infrastructure.exception.AgentNotFoundException;
import com.sofka.cotizador.infrastructure.exception.CotizacionNotFoundException;
import com.sofka.cotizador.infrastructure.exception.CotizacionVersionConflictException;

import java.time.LocalDate;

/**
 * Implementacion del caso de uso GuardarDatosGenerales.
 * Orquesta validaciones de dominio: identificacion, vigencia, agente y version optimista.
 * POJO puro — sin anotaciones de Spring. El wiring se hace en la capa de infraestructura.
 */
public class GuardarDatosGeneralesService implements GuardarDatosGeneralesUseCase {

    private final CotizacionRepositoryPort cotizacionRepository;
    private final AgentesClientPort agentesClient;

    public GuardarDatosGeneralesService(CotizacionRepositoryPort cotizacionRepository,
                                         AgentesClientPort agentesClient) {
        this.cotizacionRepository = cotizacionRepository;
        this.agentesClient = agentesClient;
    }

    @Override
    public Cotizacion ejecutar(GuardarDatosGeneralesCommand command) {

        // 1. Buscar cotizacion — 404 si no existe
        Cotizacion cotizacion = cotizacionRepository
                .findByNumeroFolio(command.numeroFolio())
                .orElseThrow(() -> new CotizacionNotFoundException(command.numeroFolio()));

        // 2. Verificar version optimista — 409 si no coincide
        if (!cotizacion.getVersion().equals(command.version())) {
            throw new CotizacionVersionConflictException(
                    command.numeroFolio(), cotizacion.getVersion(), command.version());
        }

        // 3. Normalizar numeroIdentificacion: solo digitos
        String numeroNormalizado = command.numeroIdentificacion()
                .trim()
                .replaceAll("[^0-9]", "");

        // 4. Validar identificacion segun tipo (lanza IllegalArgumentException si falla)
        if (command.tipoIdentificacion() == TipoIdentificacion.CEDULA) {
            new CedulaCiudadania(numeroNormalizado);
        } else {
            new NIT(numeroNormalizado);
        }

        // 5. Verificar que fechaInicio no sea pasada
        if (command.fechaInicio().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "La fecha de inicio de vigencia no puede ser una fecha pasada");
        }

        // 6. Validar vigencia minima de 30 dias (lanza IllegalArgumentException si falla)
        Vigencia vigencia = new Vigencia(command.fechaInicio(), command.fechaFin());

        // 7. Construir DatosAsegurado validando longitudes
        DatosAsegurado datosAsegurado = new DatosAsegurado(
                command.nombreAsegurado(),
                command.tipoIdentificacion(),
                numeroNormalizado,
                command.domicilio()
        );

        // 8. Verificar existencia del agente en core-ohs
        if (!agentesClient.existeAgente(command.agenteId())) {
            throw new AgentNotFoundException(command.agenteId());
        }

        // 9-11. Actualizar cotizacion: datos, version+1, usuarioModifico
        cotizacion.actualizarDatosGenerales(datosAsegurado, command.agenteId(), vigencia, command.usuarioUid());

        // 10. Transicionar BORRADOR → EN_PROCESO
        cotizacion.transicionarAEnProceso();

        // 12. Persistir y retornar
        return cotizacionRepository.save(cotizacion);
    }
}
