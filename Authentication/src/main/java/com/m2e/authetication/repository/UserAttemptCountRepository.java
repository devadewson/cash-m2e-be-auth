package com.m2e.authetication.repository;

import com.m2e.authetication.consts.UserAttemptType;
import com.m2e.model.sso.base.UserAttemptCount;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserAttemptCountRepository extends JpaRepository<UserAttemptCount, String> {

    @Query(
            value =
                    """
		SELECT * FROM TBL_USER_ATTEMPT_COUNT
		WHERE USR_ID = :userId
		AND TYPE = :type
		AND TRUNC(CAST(DT_UPDATED AS DATE)) = TRUNC(SYSDATE)
		""",
            nativeQuery = true)
    Optional<UserAttemptCount> findByUserIdAndTypeAndUpdatedToday(
            @Param("userId") String userId, @Param("type") String type);

    Optional<UserAttemptCount> findTopByUserIdAndTypeOrderByUpdatedDateDescCreatedDateDesc(String userId, String type);

    default Optional<UserAttemptCount> findLatestAttempt(String userId, UserAttemptType type) {
        return findTopByUserIdAndTypeOrderByUpdatedDateDescCreatedDateDesc(userId, type.name());
    }
}
