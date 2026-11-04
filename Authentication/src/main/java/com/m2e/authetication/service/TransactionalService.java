package com.m2e.authetication.service;

import com.m2e.authetication.repository.CorpUserRepository;
import com.m2e.authetication.repository.CorpUserTokenRepository;
import com.m2e.authetication.repository.UserAttemptCountRepository;
import com.m2e.model.sso.base.CorpUser;
import com.m2e.model.sso.base.CorpUserToken;
import com.m2e.model.sso.base.UserAttemptCount;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionalService {

    @Autowired
    CorpUserTokenRepository corpUserTokenRepository;

    @Autowired
    CorpUserRepository corpUserRepository;

    @Autowired
    UserAttemptCountRepository userAttemptCountRepository;

    @Transactional
    public void updateToken(CorpUserToken corpUserToken) {
        corpUserTokenRepository.save(corpUserToken);
    }

    @Transactional
    public void updateCorpUser(CorpUser corpUser) {
        corpUserRepository.save(corpUser);
    }

    @Transactional
    public void updateUserAttempt(UserAttemptCount userAttemptCount) {
        userAttemptCountRepository.save(userAttemptCount);
    }
}
