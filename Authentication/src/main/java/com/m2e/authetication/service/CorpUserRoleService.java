package com.m2e.authetication.service;

import com.m2e.authetication.consts.UserRole;
import com.m2e.authetication.repository.*;
import com.m2e.model.sso.base.*;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Transactional
@Slf4j
public class CorpUserRoleService {
    @Autowired
    CorpUserRoleRepository corpUserRoleRepository;

    public String getUserRoleCd(CorpUser corpUser) {
        UserRole userRole = getUserRole(corpUser);

        return userRole != null ? userRole.getValue() : null;
    }

    public String getUserRoleDscp(CorpUser corpUser) {
        UserRole userRole = getUserRole(corpUser);

        return userRole != null ? userRole.getDescription() : null;
    }

    private UserRole getUserRole(CorpUser corpUser) {
        List<CorpUserRole> corpUserRole = corpUserRoleRepository.findByCorpUser(corpUser);

        if (corpUserRole.isEmpty()) return null;

        return corpUserRole.stream()
                .map(r -> UserRole.fromCode(r.getSsoRole().getCode()))
                .min(Comparator.comparingInt(UserRole::getRank))
                .get();
    }
}
