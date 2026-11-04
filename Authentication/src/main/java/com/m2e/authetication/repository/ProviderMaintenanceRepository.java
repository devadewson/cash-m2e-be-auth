package com.m2e.authetication.repository;

import com.m2e.model.sso.base.ProviderMaintenance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProviderMaintenanceRepository extends JpaRepository<ProviderMaintenance, String> {
    Optional<ProviderMaintenance> findByCodeIgnoreCase(String code);
}
