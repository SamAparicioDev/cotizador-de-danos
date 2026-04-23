package com.sofka.coreOhs.infrastructure.adapter.out.persistence.repository;

import com.sofka.coreOhs.infrastructure.adapter.out.persistence.entity.ZipCodeEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ZipCodeJpaRepository extends JpaRepository<ZipCodeEntity, String> {

    Page<ZipCodeEntity> findByNivelZona(String nivelZona, Pageable pageable);
}
