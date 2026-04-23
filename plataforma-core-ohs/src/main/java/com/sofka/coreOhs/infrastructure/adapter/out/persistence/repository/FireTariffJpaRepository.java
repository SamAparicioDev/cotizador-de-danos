package com.sofka.coreOhs.infrastructure.adapter.out.persistence.repository;

import com.sofka.coreOhs.infrastructure.adapter.out.persistence.entity.FireTariffEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FireTariffJpaRepository extends JpaRepository<FireTariffEntity, String> {
}
