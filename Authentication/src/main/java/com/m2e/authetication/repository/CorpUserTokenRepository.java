package com.m2e.authetication.repository;

import com.m2e.model.sso.base.CorpUserToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CorpUserTokenRepository extends JpaRepository<CorpUserToken, String> {

    Optional<CorpUserToken> findByTokenId(String tokenId);

    Optional<CorpUserToken> findByRefreshToken(String refreshToken);

    Optional<CorpUserToken> findByUserIdAndCorporation(String userId, String corpId);

    Optional<CorpUserToken> findByUserId(String userId);

    List<CorpUserToken> findAllByUserId(String userId);
}

