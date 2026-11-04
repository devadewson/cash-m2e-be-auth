package com.m2e.authetication.repository;

import com.m2e.model.sso.base.ErrorMaintenance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ErrorMaintenanceRepository extends JpaRepository<ErrorMaintenance, String> {

    Optional<ErrorMaintenance> findBySystemCodeAndErrorCategory(String systemCode, String errorCategory);
}
