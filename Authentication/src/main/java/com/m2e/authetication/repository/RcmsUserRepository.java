package com.m2e.authetication.repository;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Slf4j
public class RcmsUserRepository {

    private final JdbcTemplate rcmsJdbcTemplate;

    @Autowired
    public RcmsUserRepository(@Qualifier("rcmsJdbcTemplate") JdbcTemplate rcmsJdbcTemplate) {
        this.rcmsJdbcTemplate = rcmsJdbcTemplate;
    }

    /**
     * Checks if the user is inactive in DTBPROD.
     *
     * @param userId user_cd
     * @param corpId org_id
     * @return true if inactive ("1"), false otherwise. Empty Optional if data is not found.
     */
    public Optional<Boolean> isUserInactive(String userId, String corpId) {
        String sql = "SELECT a.IS_INACTIVE FROM T_CORP_USR a " +
                     "INNER JOIN T_CORPS b ON b.ID = a.CORP_ID " +
                     "WHERE a.user_cd = ? AND b.ORG_ID = ?";
        try {
            String isInactive = rcmsJdbcTemplate.queryForObject(sql, String.class, userId, corpId);
            return Optional.of("1".equals(isInactive));
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty(); // User not found
        }
    }

    /**
     * Retrieves CIF NO from DTB database.
     *
     * @param userId user_cd
     * @param corpId org_id
     * @return CIF No, or empty Optional if not found.
     */
    public Optional<String> findCifNo(String userId, String corpId) {
        String sql = "SELECT b.CIF_NO FROM T_CORP_USR a " +
                     "INNER JOIN T_CORPS b ON b.ID = a.CORP_ID " +
                     "WHERE a.user_cd = ? AND b.ORG_ID = ?";
        try {
            List<String> list = rcmsJdbcTemplate.query(
                    sql,
                    (rs, rowNum) -> rs.getString("CIF_NO"),
                    userId,
                    corpId
            );
            if (list != null && !list.isEmpty() && list.get(0) != null) {
                return Optional.of(list.get(0).trim());
            }

            // Fallback: search directly from T_CORPS by ORG_ID if user_cd does not match
            String fallbackSql = "SELECT CIF_NO FROM T_CORPS WHERE ORG_ID = ?";
            List<String> fallbackList = rcmsJdbcTemplate.query(
                    fallbackSql,
                    (rs, rowNum) -> rs.getString("CIF_NO"),
                    corpId
            );
            if (fallbackList != null && !fallbackList.isEmpty() && fallbackList.get(0) != null) {
                return Optional.of(fallbackList.get(0).trim());
            }

            return Optional.empty();
        } catch (Exception e) {
            log.error("Error querying CIF_NO from DTB for user: {}, corp: {}: {}", userId, corpId, e.getMessage());
            return Optional.empty();
        }
    }
}
