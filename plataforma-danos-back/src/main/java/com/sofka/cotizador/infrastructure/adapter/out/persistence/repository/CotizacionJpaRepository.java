package com.sofka.cotizador.infrastructure.adapter.out.persistence.repository;

import com.sofka.cotizador.infrastructure.adapter.out.persistence.entity.CotizacionEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository para cotizaciones.
 * Solo define queries — la logica de negocio va en el servicio de dominio.
 */
public interface CotizacionJpaRepository extends JpaRepository<CotizacionEntity, UUID> {

    Optional<CotizacionEntity> findByNumeroFolio(String numeroFolio);

    /**
     * Lista cotizaciones del usuario autenticado con filtro opcional por folio.
     * Usado en GET /api/v1/cotizaciones con paginación (SPEC-002).
     */
    Page<CotizacionEntity> findByUsuarioModificoAndNumeroFolioContainingIgnoreCase(
            String usuarioModifico, String q, Pageable pageable);

    /**
     * Lista todas las cotizaciones del usuario autenticado sin filtro de búsqueda.
     */
    Page<CotizacionEntity> findByUsuarioModifico(String usuarioModifico, Pageable pageable);

    /**
     * Busca por folio (sin filtro de usuario) — uso de ADMINISTRADOR.
     */
    Page<CotizacionEntity> findByNumeroFolioContainingIgnoreCase(String q, Pageable pageable);
}
