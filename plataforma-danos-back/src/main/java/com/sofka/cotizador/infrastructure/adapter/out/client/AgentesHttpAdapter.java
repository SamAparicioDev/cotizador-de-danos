package com.sofka.cotizador.infrastructure.adapter.out.client;

import com.sofka.cotizador.domain.port.out.AgentesClientPort;
import com.sofka.cotizador.infrastructure.exception.ServiceUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Adaptador HTTP que consulta el catalogo de agentes en plataforma-core-ohs.
 * Usa RestClient de Spring 6 con autenticacion via SERVICE_TOKEN.
 * Lanza ServiceUnavailableException si core-ohs no responde.
 */
@Component
@Slf4j
public class AgentesHttpAdapter implements AgentesClientPort {

    private static final String AGENTS_PATH = "/v1/agents";

    private final RestClient restClient;

    public AgentesHttpAdapter(
            RestClient.Builder restClientBuilder,
            @Value("${core-ohs.base-url}") String baseUrl,
            @Value("${core-ohs.service-token}") String serviceToken) {

        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + serviceToken)
                .build();
    }

    @Override
    public boolean existeAgente(UUID agenteId) {
        try {
            List<Map<String, Object>> agentes = restClient.get()
                    .uri(AGENTS_PATH)
                    .retrieve()
                    .body(List.class);

            if (agentes == null) {
                log.warn("core-ohs retorno lista de agentes nula");
                return false;
            }

            return agentes.stream()
                    .anyMatch(agente -> {
                        Object id = agente.get("id");
                        return id != null && agenteId.toString().equals(id.toString());
                    });

        } catch (ResourceAccessException e) {
            log.error("core-ohs no disponible al consultar agentes: {}", e.getMessage());
            throw new ServiceUnavailableException("plataforma-core-ohs", e);
        } catch (Exception e) {
            log.error("Error inesperado consultando agentes en core-ohs: {}", e.getMessage());
            throw new ServiceUnavailableException("plataforma-core-ohs", e);
        }
    }
}
