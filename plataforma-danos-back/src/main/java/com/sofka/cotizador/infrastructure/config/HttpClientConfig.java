package com.sofka.cotizador.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Configuración de clientes HTTP para comunicación con servicios externos.
 * RestTemplate se usa en adaptadores HTTP (CoreOhsZoneFactorAdapter, AgentesHttpAdapter, etc.)
 */
@Configuration
public class HttpClientConfig {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
