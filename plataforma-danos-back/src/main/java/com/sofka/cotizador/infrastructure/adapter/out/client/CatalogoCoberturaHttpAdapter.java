package com.sofka.cotizador.infrastructure.adapter.out.client;

import com.sofka.cotizador.domain.port.out.CatalogoCoberturaPort;
import com.sofka.cotizador.infrastructure.exception.CatalogoNoDisponibleException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Slf4j
public class CatalogoCoberturaHttpAdapter implements CatalogoCoberturaPort {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public CatalogoCoberturaHttpAdapter(RestTemplate restTemplate, String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    @Override
    public List<CoberturaDefinicion> obtenerCatalogo() {
        String url = baseUrl + "/v1/coverages";
        try {
            CoberturaDefinicion[] coberturas = restTemplate.getForObject(url, CoberturaDefinicion[].class);
            if (coberturas == null) return List.of();
            return Arrays.asList(coberturas);
        } catch (Exception e) {
            log.error("Error obteniendo catalogo de coberturas: {}", e.getMessage());
            throw new CatalogoNoDisponibleException("No se pudo obtener catalogo de coberturas", e);
        }
    }
}
