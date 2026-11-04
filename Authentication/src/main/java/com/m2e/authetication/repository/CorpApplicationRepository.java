package com.m2e.authetication.repository;

import com.m2e.model.sso.base.Corp;
import com.m2e.model.sso.base.ApplicationMaintenance;
import com.m2e.model.sso.base.CorpApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CorpApplicationRepository extends JpaRepository<CorpApplication, String> {
    boolean existsByCorporationAndApplication(Corp corp, ApplicationMaintenance app);
}
