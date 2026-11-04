package com.m2e.authetication.repository;

import com.m2e.model.sso.base.UserStatusMaintenance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserStatusMaintenanceRepository extends JpaRepository<UserStatusMaintenance, String> {

    Optional<UserStatusMaintenance> findByCode(String  cd);
}
