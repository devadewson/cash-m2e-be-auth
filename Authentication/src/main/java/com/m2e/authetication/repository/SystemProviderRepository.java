package com.m2e.authetication.repository;

import com.m2e.model.sso.audit.SystemProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SystemProviderRepository extends JpaRepository<SystemProvider, String> {

    SystemProvider findByCode(String code);
}
