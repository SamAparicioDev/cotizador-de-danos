package com.sofka.cotizador.infrastructure.adapter.out.client;

import com.sofka.cotizador.domain.port.out.FireTariffLookupPort;
import com.sofka.cotizador.infrastructure.exception.FireTariffNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

@Slf4j
public class FireTariffHttpAdapter implements FireTariffLookupPort {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public FireTariffHttpAdapter(RestTemplate restTemplate, String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    @Override
    public BigDecimal obtenerTasaIncendio(String claveIncendio) {
        String url = baseUrl + "/v1/tariffs/fire?clave_incendio=" + claveIncendio;
        try {
            FireTariffResponse response = restTemplate.getForObject(url, FireTariffResponse.class);
            if (response == null || response.tasaBaseIncendio() == null) {
                throw new FireTariffNotFoundException(claveIncendio);
            }
            return new BigDecimal(response.tasaBaseIncendio());
        } catch (FireTariffNotFoundException e) {
            throw e;
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new FireTariffNotFoundException(claveIncendio);
            }
            throw e;
        } catch (ResourceAccessException e) {
            throw new RuntimeException("Timeout consultando tarifa incendio para: " + claveIncendio, e);
        }
    }

    private record FireTariffResponse(String claveIncendio, String tasaBaseIncendio) {}
}
