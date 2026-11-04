package com.m2e.authetication.repository;


import com.m2e.model.sso.base.AuthenticationMethodMaintenance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TblMtAuthMtdRespository extends JpaRepository<AuthenticationMethodMaintenance, String> {
}
