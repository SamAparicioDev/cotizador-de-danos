package com.sofka.coreOhs.infrastructure.adapter.out.persistence.mapper;

import com.sofka.coreOhs.domain.zipcode.model.ZipCode;
import com.sofka.coreOhs.infrastructure.adapter.out.persistence.entity.ZipCodeEntity;
import org.springframework.stereotype.Component;

@Component
public class ZipCodeMapper {

    public ZipCodeEntity toEntity(ZipCode zipCode) {
        return new ZipCodeEntity(
                zipCode.getCodigoPostal(),
                zipCode.getNivelZona(),
                zipCode.getColonia(),
                zipCode.getMunicipio(),
                zipCode.getEstadoGeo(),
                zipCode.getUpdatedAt()
        );
    }

    public ZipCode toDomain(ZipCodeEntity entity) {
        return ZipCode.reconstituir(
                entity.getCodigoPostal(),
                entity.getNivelZona(),
                entity.getColonia(),
                entity.getMunicipio(),
                entity.getEstadoGeo(),
                entity.getUpdatedAt()
        );
    }
}
