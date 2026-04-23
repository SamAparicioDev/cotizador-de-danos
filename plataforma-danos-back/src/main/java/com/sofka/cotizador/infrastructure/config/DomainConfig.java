package com.sofka.cotizador.infrastructure.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sofka.cotizador.domain.port.in.GestionCoberturasUseCase;
import com.sofka.cotizador.domain.port.in.GestionUbicacionesUseCase;
import com.sofka.cotizador.domain.port.out.AgentesClientPort;
import com.sofka.cotizador.domain.port.out.CatalogoCoberturaPort;
import com.sofka.cotizador.domain.port.out.CoreOhsPort;
import com.sofka.cotizador.domain.port.out.CotizacionRepositoryPort;
import com.sofka.cotizador.domain.port.out.FireTariffLookupPort;
import com.sofka.cotizador.domain.port.out.IdempotencyKeyRepositoryPort;
import com.sofka.cotizador.domain.port.out.ZipCodeLookupPort;
import com.sofka.cotizador.domain.port.out.ZoneFactorLookupPort;
import com.sofka.cotizador.domain.service.CalculoPrimaService;
import com.sofka.cotizador.domain.service.CrearCotizacionService;
import com.sofka.cotizador.domain.service.GestionCoberturasService;
import com.sofka.cotizador.domain.service.GestionUbicacionesService;
import com.sofka.cotizador.domain.service.GuardarDatosGeneralesService;
import com.sofka.cotizador.infrastructure.adapter.out.client.CatalogoCoberturaHttpAdapter;
import com.sofka.cotizador.infrastructure.adapter.out.client.FireTariffHttpAdapter;
import com.sofka.cotizador.infrastructure.adapter.out.persistence.mapper.CotizacionMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

/**
 * Configuracion de beans del dominio.
 * Wiring de servicios de dominio con sus dependencias de infraestructura via inyeccion de constructor.
 * El dominio no tiene anotaciones de Spring — este archivo hace el puente.
 */
@Configuration
public class DomainConfig {

    @Bean
    public GuardarDatosGeneralesService guardarDatosGeneralesService(
            CotizacionRepositoryPort cotizacionRepositoryPort,
            AgentesClientPort agentesClientPort) {
        return new GuardarDatosGeneralesService(cotizacionRepositoryPort, agentesClientPort);
    }

    @Bean
    public CrearCotizacionService crearCotizacionService(
            CotizacionRepositoryPort cotizacionRepositoryPort,
            CoreOhsPort coreOhsPort,
            IdempotencyKeyRepositoryPort idempotencyKeyRepositoryPort,
            ObjectMapper objectMapper) {
        return new CrearCotizacionService(
                cotizacionRepositoryPort,
                coreOhsPort,
                idempotencyKeyRepositoryPort,
                objectMapper);
    }

    @Bean
    public CalculoPrimaService calculoPrimaService(
            CotizacionRepositoryPort cotizacionRepositoryPort,
            ZoneFactorLookupPort zoneFactorLookupPort,
            @Value("${calculo.recargo-comercial:1.25}") BigDecimal recargoComercial) {
        return new CalculoPrimaService(cotizacionRepositoryPort, zoneFactorLookupPort, recargoComercial);
    }

    @Bean
    public CotizacionMapper cotizacionMapper() {
        return new CotizacionMapper();
    }

    @Bean
    public FireTariffLookupPort fireTariffLookupPort(RestTemplate restTemplate,
            @Value("${plataforma-core-ohs.base-url:http://localhost:9091}") String baseUrl) {
        return new FireTariffHttpAdapter(restTemplate, baseUrl);
    }

    @Bean
    public CatalogoCoberturaPort catalogoCoberturaPort(RestTemplate restTemplate,
            @Value("${plataforma-core-ohs.base-url:http://localhost:9091}") String baseUrl) {
        return new CatalogoCoberturaHttpAdapter(restTemplate, baseUrl);
    }

    @Bean
    public GestionCoberturasUseCase gestionCoberturasUseCase(
            CotizacionRepositoryPort cotizacionRepositoryPort,
            FireTariffLookupPort fireTariffLookupPort,
            CatalogoCoberturaPort catalogoCoberturaPort) {
        return new GestionCoberturasService(cotizacionRepositoryPort,
                fireTariffLookupPort, catalogoCoberturaPort);
    }

    @Bean
    public GestionUbicacionesUseCase gestionUbicacionesUseCase(
            CotizacionRepositoryPort cotizacionRepositoryPort,
            ZipCodeLookupPort zipCodeLookupPort) {
        return new GestionUbicacionesService(cotizacionRepositoryPort, zipCodeLookupPort);
    }
}
