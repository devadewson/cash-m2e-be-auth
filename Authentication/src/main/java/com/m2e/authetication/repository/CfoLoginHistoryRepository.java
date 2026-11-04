package com.m2e.authetication.repository;

import com.m2e.model.sso.base.CfoLoginHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CfoLoginHistoryRepository extends JpaRepository<CfoLoginHistory, String> {
    Optional<CfoLoginHistory> findFirstByRefreshToken(String refreshToken);

    Optional<CfoLoginHistory> findFirstBySessionId(String refreshToken);

    Optional<CfoLoginHistory> findFirstByUserIdAndSessionIdIsNotNullOrderByLoginTimeDesc(String userId);

}
