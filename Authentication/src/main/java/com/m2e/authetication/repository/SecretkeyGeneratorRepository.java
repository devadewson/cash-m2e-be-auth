package com.m2e.authetication.repository;

import com.m2e.model.sso.base.SecretkeyGenerator;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface SecretkeyGeneratorRepository extends JpaRepository<SecretkeyGenerator, String> {

    @Query(value="SELECT secretGenerator FROM SecretkeyGenerator secretGenerator  ORDER by createdDate DESC")
    SecretkeyGenerator findTop1();
}
