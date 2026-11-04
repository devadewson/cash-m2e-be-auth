package com.m2e.authetication.repository;

import com.m2e.model.sso.base.CountryMaintenance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CountryMaintenanceRepository extends JpaRepository<CountryMaintenance, String> {
    Optional<CountryMaintenance> findByCode(String code);
}
