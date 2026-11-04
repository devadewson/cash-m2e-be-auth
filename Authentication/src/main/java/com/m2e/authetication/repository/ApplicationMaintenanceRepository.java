package com.m2e.authetication.repository;

import com.m2e.model.sso.base.ApplicationMaintenance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationMaintenanceRepository extends JpaRepository<ApplicationMaintenance, String> {
    List<ApplicationMaintenance> findByIdInAndIsDeleted(List<String> ids, boolean nonDeleted);

    Optional<ApplicationMaintenance> findByCode(String code);

    Optional<List<ApplicationMaintenance>> findByCodeIn(List<String> code);
}
