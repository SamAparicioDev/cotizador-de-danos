package com.sofka.coreOhs.infrastructure.adapter.out.persistence;

import com.sofka.coreOhs.domain.folio.port.out.FolioGeneratorPort;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Adaptador de salida: genera folios usando la secuencia folio_sequence de PostgreSQL.
 * La secuencia garantiza unicidad atómica sin colisiones bajo concurrencia.
 * SPEC-002 — Gestión de Folio de Cotización.
 */
@Repository
public class FolioGeneratorJpaAdapter implements FolioGeneratorPort {

    @PersistenceContext
    private EntityManager em;

    @Override
    @Transactional
    public String generarNuevoFolio() {
        Long seq = ((Number) em.createNativeQuery(
                "SELECT nextval('folio_sequence')").getSingleResult()).longValue();
        return String.format("COT-%06d", seq);
    }
}
