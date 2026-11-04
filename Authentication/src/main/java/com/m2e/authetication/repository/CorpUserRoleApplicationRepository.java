package com.m2e.authetication.repository;

import com.m2e.model.sso.base.ApplicationMaintenance;
import com.m2e.model.sso.base.CorpUserRole;
import com.m2e.model.sso.base.CorpUserRoleApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CorpUserRoleApplicationRepository extends JpaRepository<CorpUserRoleApplication, String> {
    boolean existsByCorpUserRoleAndApplication(CorpUserRole corpUserRole, ApplicationMaintenance app);
}
