package com.sofka.cotizador.infrastructure.adapter.out.persistence;

import com.sofka.cotizador.domain.model.Cotizacion;
import com.sofka.cotizador.domain.port.out.CotizacionRepositoryPort;
import com.sofka.cotizador.infrastructure.adapter.out.persistence.mapper.CotizacionMapper;
import com.sofka.cotizador.infrastructure.adapter.out.persistence.repository.CotizacionJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Adaptador JPA que implementa CotizacionRepositoryPort.
 * Traduce entre el modelo de dominio y la entidad JPA usando CotizacionMapper.
 */
@Component
@RequiredArgsConstructor
public class CotizacionJpaAdapter implements CotizacionRepositoryPort {

    private final CotizacionJpaRepository jpaRepository;
    private final CotizacionMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public Optional<Cotizacion> findByNumeroFolio(String numeroFolio) {
        return jpaRepository.findByNumeroFolio(numeroFolio)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional
    public Cotizacion save(Cotizacion cotizacion) {
        var entity = mapper.toEntity(cotizacion);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Cotizacion> findByUsuario(String usuarioUid, String q, Pageable pageable) {
        if (q != null && !q.isBlank()) {
            return jpaRepository
                    .findByUsuarioModificoAndNumeroFolioContainingIgnoreCase(usuarioUid, q, pageable)
                    .map(mapper::toDomain);
        }
        return jpaRepository.findByUsuarioModifico(usuarioUid, pageable)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Cotizacion> findAll(String q, Pageable pageable) {
        if (q != null && !q.isBlank()) {
            return jpaRepository
                    .findByNumeroFolioContainingIgnoreCase(q, pageable)
                    .map(mapper::toDomain);
        }
        return jpaRepository.findAll(pageable).map(mapper::toDomain);
    }
}
