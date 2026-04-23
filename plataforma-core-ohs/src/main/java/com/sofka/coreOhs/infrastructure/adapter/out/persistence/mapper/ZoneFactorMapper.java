package com.sofka.coreOhs.infrastructure.adapter.out.persistence.mapper;

import com.sofka.coreOhs.domain.zonefactor.model.ZoneFactor;
import com.sofka.coreOhs.infrastructure.adapter.out.persistence.entity.ZoneFactorEntity;
import org.springframework.stereotype.Component;

@Component
public class ZoneFactorMapper {

    public ZoneFactorEntity toEntity(ZoneFactor factor) {
        return new ZoneFactorEntity(
                factor.getNivelZona(),
                factor.getFactorTEV(),
                factor.getFactorFHM(),
                factor.getUpdatedAt()
        );
    }

    public ZoneFactor toDomain(ZoneFactorEntity entity) {
        return ZoneFactor.reconstituir(
                entity.getNivelZona(),
                entity.getFactorTev(),
                entity.getFactorFhm(),
                entity.getUpdatedAt()
        );
    }
}
