package com.sofka.cotizador.domain.port.out;

import com.sofka.cotizador.domain.model.Cotizacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

/**
 * Puerto de salida (output port) para la persistencia de cotizaciones.
 * El dominio define el contrato; la infraestructura lo implementa.
 */
public interface CotizacionRepositoryPort {

    Optional<Cotizacion> findByNumeroFolio(String numeroFolio);

    Cotizacion save(Cotizacion cotizacion);

    /**
     * Lista cotizaciones del usuario con filtro opcional por folio (SPEC-002).
     */
    Page<Cotizacion> findByUsuario(String usuarioUid, String q, Pageable pageable);

    /**
     * Lista TODAS las cotizaciones (uso exclusivo de ADMINISTRADOR).
     * Filtra opcionalmente por folio con el parámetro q.
     */
    Page<Cotizacion> findAll(String q, Pageable pageable);
}
