package com.sofka.cotizador.infrastructure.adapter.out.client;

import com.sofka.cotizador.domain.exception.ZoneFactorNoEncontradoException;
import com.sofka.cotizador.domain.model.vo.ZoneFactor;
import com.sofka.cotizador.domain.port.out.ZoneFactorLookupPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

/**
 * Adaptador de salida que implementa ZoneFactorLookupPort.
 * Obtiene factores de zona desde plataforma-core-ohs via HTTP.
 */
@Component
@Slf4j
public class CoreOhsZoneFactorAdapter implements ZoneFactorLookupPort {

    private final RestTemplate restTemplate;
    private final String coreOhsBaseUrl;
    private final String serviceToken;

    public CoreOhsZoneFactorAdapter(
            RestTemplate restTemplate,
            @Value("${core-ohs.base-url}") String coreOhsBaseUrl,
            @Value("${core-ohs.service-token}") String serviceToken) {
        this.restTemplate = restTemplate;
        this.coreOhsBaseUrl = coreOhsBaseUrl;
        this.serviceToken = serviceToken;
    }

    @Override
    public ZoneFactor obtenerFactores(String nivelZona) {
        try {
            String url = coreOhsBaseUrl + "/v1/zone-factors/" + nivelZona;
            log.debug("Obteniendo factores de zona para: {}", nivelZona);

            HttpHeaders headers = new HttpHeaders();
            headers.set("X-Service-Token", serviceToken);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Void> request = new HttpEntity<>(headers);

            ResponseEntity<ZoneFactorResponse> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                request,
                ZoneFactorResponse.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                ZoneFactorResponse body = response.getBody();
                log.debug("Factor de zona obtenido: {} -> TEV={}, FHM={}",
                    nivelZona, body.factorTev(), body.factorFhm());
                
                return new ZoneFactor(body.nivelZona(), body.factorTev(), body.factorFhm());
            } else {
                throw new ZoneFactorNoEncontradoException(
                    "Factor de zona no encontrado: " + nivelZona);
            }

        } catch (RestClientException e) {
            log.error("Error al obtener factor de zona {}: {}", nivelZona, e.getMessage());
            throw new ZoneFactorNoEncontradoException(
                "Error al consultar servicio de zone factors: " + nivelZona, e);
        }
    }

    /**
     * DTO interno para mapear la respuesta HTTP de plataforma-core-ohs.
     */
    record ZoneFactorResponse(
        String nivelZona,
        BigDecimal factorTev,
        BigDecimal factorFhm
    ) {}
}
