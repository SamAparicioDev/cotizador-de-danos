package com.sofka.coreOhs.infrastructure.adapter.out.persistence.repository;

import com.sofka.coreOhs.infrastructure.adapter.out.persistence.entity.ZoneFactorEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ZoneFactorJpaRepository extends JpaRepository<ZoneFactorEntity, String> {
}
