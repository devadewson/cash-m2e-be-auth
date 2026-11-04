package com.m2e.authetication.repository;

import com.m2e.model.sso.base.CorpStatusMaintenance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CorpStatusMaintenanceRepository extends JpaRepository<CorpStatusMaintenance, String> {
    Optional<CorpStatusMaintenance> findByCodeIgnoreCase(String code);
}
