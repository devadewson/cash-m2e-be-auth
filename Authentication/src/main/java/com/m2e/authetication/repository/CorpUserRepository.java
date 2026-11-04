package com.m2e.authetication.repository;

import com.m2e.model.sso.base.CorpUser;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CorpUserRepository extends JpaRepository<CorpUser, String> {

    Optional<CorpUser> findByUserIdAndIsDeletedAndIsDeactivated(
            String userId, Boolean isDeleted, Boolean isDeactivated);

    Optional<CorpUser> findByUserIdAndIsDeletedFalseAndIsDeactivatedFalse(String userId);

    default Optional<CorpUser> findByUserId(String userId) {
        return findByUserIdAndIsDeletedFalseAndIsDeactivatedFalse(userId);
    }
}
