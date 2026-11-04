package com.m2e.authetication.repository;

import com.m2e.model.sso.base.CorpUser;
import com.m2e.model.sso.base.CorpUserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CorpUserRoleRepository extends JpaRepository<CorpUserRole, String> {
    List<CorpUserRole> findByCorpUser(CorpUser corpUser);

}
