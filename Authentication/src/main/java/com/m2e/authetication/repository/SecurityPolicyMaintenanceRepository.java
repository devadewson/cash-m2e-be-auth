package com.m2e.authetication.repository;

import com.m2e.model.sso.base.SecurityPolicyMaintenance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface SecurityPolicyMaintenanceRepository extends JpaRepository<SecurityPolicyMaintenance, String> {
    @Query(value = "SELECT id, mt_appr_sts, appr_by, category, cd, created_by, dt_created, ts_created, dscp, is_deactivated, is_del, is_sys, policy, sys_pvd_cd, updated_by, dt_updated, ts_updated, value, version FROM tbl_mt_security_policy WHERE category = :category AND cd IN (:code)", nativeQuery = true)
    Optional<List<SecurityPolicyMaintenance>> findByCategoryAndCodeIn(@Param("category") String category, @Param("code") List<String> code);
}
