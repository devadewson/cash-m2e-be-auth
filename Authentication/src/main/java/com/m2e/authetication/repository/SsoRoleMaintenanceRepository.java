package com.m2e.authetication.repository;

import com.m2e.model.sso.base.SsoRoleMaintenance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SsoRoleMaintenanceRepository extends JpaRepository<SsoRoleMaintenance, String> {
    Optional<SsoRoleMaintenance> findByCode(String code);
    List<SsoRoleMaintenance> findByCodeIn(List<String> codes);
}
