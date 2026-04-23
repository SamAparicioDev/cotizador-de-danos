package com.sofka.cotizador.domain.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sofka.cotizador.domain.model.Cotizacion;
import com.sofka.cotizador.domain.port.in.CrearCotizacionCommand;
import com.sofka.cotizador.domain.port.in.CrearCotizacionUseCase;
import com.sofka.cotizador.domain.port.out.CoreOhsPort;
import com.sofka.cotizador.domain.port.out.CotizacionRepositoryPort;
import com.sofka.cotizador.domain.port.out.IdempotencyKeyRepositoryPort;
import com.sofka.cotizador.infrastructure.adapter.in.web.dto.CotizacionResponse;

import java.time.Instant;
import java.util.regex.Pattern;

/**
 * Servicio de dominio para crear cotizaciones con soporte de idempotencia.
 * POJO puro — sin anotaciones de Spring. El wiring se hace en la configuración de la app.
 * SPEC-002 — Gestión de Folio de Cotización.
 *
 * Flujo:
 * 1. Validar formato UUID v4 del idempotencyKey
 * 2. Buscar en idempotency_keys → si existe, retornar respuesta cacheada (NO nueva)
 * 3. Llamar CoreOhsPort.generarFolio()
 * 4. Crear Cotizacion con estado BORRADOR, version=1
 * 5. Guardar en cotizaciones
 * 6. Serializar y guardar en idempotency_keys
 * 7. Retornar resultado marcado como nuevo
 */
public class CrearCotizacionService implements CrearCotizacionUseCase {

    private static final Pattern UUID_V4_PATTERN = Pattern.compile(
            "^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$"
    );

    private final CotizacionRepositoryPort cotizacionRepository;
    private final CoreOhsPort coreOhsPort;
    private final IdempotencyKeyRepositoryPort idempotencyKeyRepository;
    private final ObjectMapper objectMapper;

    public CrearCotizacionService(CotizacionRepositoryPort cotizacionRepository,
                                   CoreOhsPort coreOhsPort,
                                   IdempotencyKeyRepositoryPort idempotencyKeyRepository,
                                   ObjectMapper objectMapper) {
        this.cotizacionRepository = cotizacionRepository;
        this.coreOhsPort = coreOhsPort;
        this.idempotencyKeyRepository = idempotencyKeyRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public CrearCotizacionResult crear(CrearCotizacionCommand command) {

        // 1. Validar formato UUID v4
        if (command.idempotencyKey() == null
                || !UUID_V4_PATTERN.matcher(command.idempotencyKey()).matches()) {
            throw new IllegalArgumentException(
                    "Idempotency-Key debe ser un UUID v4 válido: " + command.idempotencyKey());
        }

        // 2. Buscar en cache de idempotencia
        var cached = idempotencyKeyRepository.findResponseByKey(command.idempotencyKey());
        if (cached.isPresent()) {
            try {
                CotizacionResponse response = objectMapper.readValue(
                        cached.get(), CotizacionResponse.class);
                // Reconstruir dominio desde la respuesta cacheada para retornar
                Cotizacion cotizacion = cotizacionRepository
                        .findByNumeroFolio(response.numeroFolio())
                        .orElse(buildCotizacionFromResponse(response));
                return new CrearCotizacionResult(cotizacion, false);
            } catch (JsonProcessingException e) {
                // Si no se puede deserializar el cache, continúa creando una nueva
            }
        }

        // 3. Generar folio en core-ohs
        String numeroFolio = coreOhsPort.generarFolio();

        // 4. Crear aggregate Cotizacion con estado BORRADOR
        Cotizacion cotizacion = new Cotizacion(
                null,
                numeroFolio,
                "BORRADOR",
                1,
                command.usuarioUid(),
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                Instant.now(),
                Instant.now()
        );

        // 5. Persistir cotización
        Cotizacion guardada = cotizacionRepository.save(cotizacion);

        // 6. Serializar y cachear respuesta de idempotencia
        CotizacionResponse response = CotizacionResponse.fromDomain(guardada);
        try {
            String json = objectMapper.writeValueAsString(response);
            idempotencyKeyRepository.save(command.idempotencyKey(), json);
        } catch (JsonProcessingException e) {
            // Si falla la serialización del cache, no bloqueamos la creación
        }

        // 7. Retornar resultado como nuevo
        return new CrearCotizacionResult(guardada, true);
    }

    private Cotizacion buildCotizacionFromResponse(CotizacionResponse response) {
        return new Cotizacion(
                null,
                response.numeroFolio(),
                response.estadoCotizacion(),
                response.version(),
                response.usuarioModifico(),
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                response.createdAt(),
                response.updatedAt()
        );
    }
}
