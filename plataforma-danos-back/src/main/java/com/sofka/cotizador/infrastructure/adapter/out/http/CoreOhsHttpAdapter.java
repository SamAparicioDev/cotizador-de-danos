package com.sofka.cotizador.infrastructure.adapter.out.http;

import com.sofka.cotizador.domain.port.out.CoreOhsPort;
import com.sofka.cotizador.infrastructure.exception.ServiceUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Adaptador HTTP de salida: llama a POST /v1/folios en plataforma-core-ohs.
 * Usa RestClient (Spring 6) con token de servicio para autenticación entre servicios.
 * SPEC-002 — Gestión de Folio de Cotización.
 */
@Slf4j
@Component
public class CoreOhsHttpAdapter implements CoreOhsPort {

    private final RestClient restClient;

    public CoreOhsHttpAdapter(
            @Value("${core-ohs.base-url:http://plataforma-core-ohs:8081}") String baseUrl,
            @Value("${core-ohs.service-token:}") String serviceToken) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + serviceToken)
                .build();
    }

    @Override
    public String generarFolio() {
        try {
            log.debug("Solicitando nuevo folio a core-ohs");
            FolioResponse response = restClient.post()
                    .uri("/v1/folios")
                    .retrieve()
                    .body(FolioResponse.class);

            if (response == null || response.numeroFolio() == null) {
                throw new ServiceUnavailableException("plataforma-core-ohs",
                        new IllegalStateException("Respuesta vacía de core-ohs"));
            }

            log.info("Folio generado por core-ohs: {}", response.numeroFolio());
            return response.numeroFolio();

        } catch (RestClientException e) {
            log.error("Error al contactar plataforma-core-ohs: {}", e.getMessage());
            throw new ServiceUnavailableException("plataforma-core-ohs", e);
        }
    }

    /**
     * DTO interno para deserializar la respuesta de core-ohs.
     */
    private record FolioResponse(String numeroFolio) {}
}
