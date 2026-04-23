package com.sofka.cotizador.infrastructure.adapter.out.http;

import com.sofka.cotizador.domain.exception.ZipCodeNotFoundException;
import com.sofka.cotizador.domain.port.out.ZipCodeLookupPort;
import com.sofka.cotizador.infrastructure.exception.ServiceUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Slf4j
@Component
public class ZipCodeHttpAdapter implements ZipCodeLookupPort {

    private final RestClient restClient;

    public ZipCodeHttpAdapter(
            @Value("${core-ohs.base-url:http://plataforma-core-ohs:8081}") String baseUrl,
            @Value("${core-ohs.service-token:}") String serviceToken) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + serviceToken)
                .build();
    }

    @Override
    public ZipCodeInfo obtenerDatos(String codigoPostal) {
        try {
            log.debug("Consultando codigo postal {} en core-ohs", codigoPostal);
            ZipCodeResponse response = restClient.get()
                    .uri("/v1/zip-codes/{cp}", codigoPostal)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                        throw new ZipCodeNotFoundException(codigoPostal);
                    })
                    .body(ZipCodeResponse.class);

            if (response == null) {
                throw new ServiceUnavailableException("plataforma-core-ohs",
                        new IllegalStateException("Respuesta vacia de core-ohs"));
            }

            return new ZipCodeInfo(
                    response.codigoPostal(),
                    response.zona() != null ? response.zona().tipo() : null,
                    response.zona() != null ? response.zona().nivel() : null,
                    response.colonia(),
                    response.municipio()
            );
        } catch (ZipCodeNotFoundException e) {
            throw e;
        } catch (RestClientException e) {
            log.error("Error al contactar core-ohs para CP {}: {}", codigoPostal, e.getMessage());
            throw new ServiceUnavailableException("plataforma-core-ohs", e);
        }
    }

    private record ZipCodeResponse(String codigoPostal, ZonaResponse zona, String colonia, String municipio) {}
    private record ZonaResponse(String tipo, String nivel) {}
}
