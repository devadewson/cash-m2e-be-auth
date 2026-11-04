package com.m2e.authetication.repository;

import com.m2e.model.sso.base.Corp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CorpRepository extends JpaRepository<Corp, String> {

    Corp findByCorpId(String corpId);
}
