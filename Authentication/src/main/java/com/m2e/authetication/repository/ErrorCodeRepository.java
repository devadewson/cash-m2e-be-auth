package com.m2e.authetication.repository;

import com.m2e.model.sso.base.ErrorMaintenance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ErrorCodeRepository extends JpaRepository<ErrorMaintenance, String> {
    Optional<ErrorMaintenance> findByErrorCategoryAndHostSystemAndSystemCode(String hostErrorCategory, String hostSystem, String reponseCode);
}
