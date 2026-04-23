package com.sofka.coreOhs.infrastructure.adapter.out.persistence.mapper;

import com.sofka.coreOhs.domain.firetariff.model.FireTariff;
import com.sofka.coreOhs.infrastructure.adapter.out.persistence.entity.FireTariffEntity;
import org.springframework.stereotype.Component;

@Component
public class FireTariffMapper {

    public FireTariffEntity toEntity(FireTariff tariff) {
        return new FireTariffEntity(
                tariff.getClaveIncendio(),
                tariff.getTasaBase(),
                tariff.getDescripcion(),
                tariff.getUpdatedAt()
        );
    }

    public FireTariff toDomain(FireTariffEntity entity) {
        return FireTariff.reconstituir(
                entity.getClaveIncendio(),
                entity.getTasaBase(),
                entity.getDescripcion(),
                entity.getUpdatedAt()
        );
    }
}
