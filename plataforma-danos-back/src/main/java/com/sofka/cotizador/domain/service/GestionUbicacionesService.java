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
import com.sofka.cotizador.infrastructure.exception.CotizacionNotFoundException;
import com.sofka.cotizador.infrastructure.exception.CotizacionVersionConflictException;

import java.time.Instant;
import java.util.UUID;

public class GestionUbicacionesService implements GestionUbicacionesUseCase {

    private final CotizacionRepositoryPort cotizacionRepository;
    private final ZipCodeLookupPort zipCodeLookupPort;

    public GestionUbicacionesService(CotizacionRepositoryPort cotizacionRepository,
                                     ZipCodeLookupPort zipCodeLookupPort) {
        this.cotizacionRepository = cotizacionRepository;
        this.zipCodeLookupPort = zipCodeLookupPort;
    }

    @Override
    public Cotizacion agregarUbicacion(AgregarUbicacionCommand command) {
        Cotizacion cotizacion = cotizacionRepository.findByNumeroFolio(command.numeroFolio())
                .orElseThrow(() -> new CotizacionNotFoundException(command.numeroFolio()));

        ZipCodeLookupPort.ZipCodeInfo zipInfo = zipCodeLookupPort.obtenerDatos(command.codigoPostal());

        Ubicacion ubicacion = new Ubicacion(
                UUID.randomUUID().toString(),
                command.descripcionUbicacion(),
                command.codigoPostal(),
                new Zona(zipInfo.zonaTipo(), zipInfo.zonaNivel()),
                zipInfo.colonia(),
                zipInfo.municipio(),
                new Giro(command.giroNombre(), command.giroClave()),
                EstadoUbicacion.COMPLETA,
                Instant.now(),
                Instant.now()
        );

        cotizacion.agregarUbicacion(ubicacion);
        return cotizacionRepository.save(cotizacion);
    }

    @Override
    public Cotizacion actualizarUbicacion(ActualizarUbicacionCommand command) {
        Cotizacion cotizacion = cotizacionRepository.findByNumeroFolio(command.numeroFolio())
                .orElseThrow(() -> new CotizacionNotFoundException(command.numeroFolio()));

        if (!cotizacion.getVersion().equals(command.version())) {
            throw new CotizacionVersionConflictException(
                    command.numeroFolio(), cotizacion.getVersion(), command.version());
        }

        Ubicacion existente = cotizacion.buscarUbicacion(command.ubicacionId())
                .orElseThrow(() -> new IllegalArgumentException("Ubicacion no encontrada: " + command.ubicacionId()));

        Zona zona = existente.getZona();
        String colonia = existente.getColonia();
        String municipio = existente.getMunicipio();
        if (!existente.getCodigoPostal().equals(command.codigoPostal())) {
            ZipCodeLookupPort.ZipCodeInfo zipInfo = zipCodeLookupPort.obtenerDatos(command.codigoPostal());
            zona = new Zona(zipInfo.zonaTipo(), zipInfo.zonaNivel());
            colonia = zipInfo.colonia();
            municipio = zipInfo.municipio();
        }

        Ubicacion actualizada = new Ubicacion(
                command.ubicacionId(),
                command.descripcionUbicacion(),
                command.codigoPostal(),
                zona,
                colonia,
                municipio,
                new Giro(command.giroNombre(), command.giroClave()),
                EstadoUbicacion.COMPLETA,
                existente.getFechaCreacion(),
                Instant.now()
        );

        cotizacion.actualizarUbicacion(command.ubicacionId(), actualizada);
        return cotizacionRepository.save(cotizacion);
    }

    @Override
    public Cotizacion eliminarUbicacion(EliminarUbicacionCommand command) {
        Cotizacion cotizacion = cotizacionRepository.findByNumeroFolio(command.numeroFolio())
                .orElseThrow(() -> new CotizacionNotFoundException(command.numeroFolio()));

        if (command.version() != null && !cotizacion.getVersion().equals(command.version())) {
            throw new CotizacionVersionConflictException(
                    command.numeroFolio(), cotizacion.getVersion(), command.version());
        }

        boolean esUltima = cotizacion.getUbicaciones().size() == 1;
        String estado = cotizacion.getEstadoCotizacion();
        if (esUltima && ("EN_PROCESO".equals(estado) || "CALCULADA".equals(estado))) {
            throw new UltimaUbicacionException();
        }

        cotizacion.eliminarUbicacion(command.ubicacionId());
        return cotizacionRepository.save(cotizacion);
    }

    @Override
    public Cotizacion listarUbicaciones(String numeroFolio) {
        return cotizacionRepository.findByNumeroFolio(numeroFolio)
                .orElseThrow(() -> new CotizacionNotFoundException(numeroFolio));
    }
}
