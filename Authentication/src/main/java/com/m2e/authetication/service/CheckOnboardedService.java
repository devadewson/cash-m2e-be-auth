package com.m2e.authetication.service;

import com.m2e.authetication.dto.hardtokenotp.ApplicationRoleResDto;
import com.m2e.authetication.dto.hardtokenotp.CheckOnboardResult;
import com.m2e.authetication.dto.login.QueryUserProfileResponse;
import com.m2e.authetication.exception.ResourceNotFoundException;
import com.m2e.authetication.repository.ApplicationMaintenanceRepository;
import com.m2e.authetication.repository.CorpUserRepository;
import com.m2e.model.sso.base.CorpUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class CheckOnboardedService {

    @Autowired
    RCASService rcasService;

    @Autowired
    CorpUserRepository corpUserRepository;

    @Autowired
    ApplicationMaintenanceRepository applicationMaintenanceRepository;

    public CheckOnboardResult checkOnboard(String userId, QueryUserProfileResponse userProfile) {
        Optional<CorpUser> corpUserOpt = corpUserRepository.findByUserIdAndIsDeletedAndIsDeactivated(userId, false, false);

        if (userProfile == null) {
            throw new ResourceNotFoundException("Requested UserId not found in system: " + userId);
        }

        List<String> applicationCodes = Arrays.asList(userProfile.getApplication().split("\\|"));
        List<ApplicationRoleResDto> applicationList = getApplicationList(applicationCodes);

        return new CheckOnboardResult(corpUserOpt.isPresent(), corpUserOpt.orElse(null), applicationList);
    }

    private List<ApplicationRoleResDto> getApplicationList(List<String> applicationCodes) {
        log.info("Executing getApplicationList...");
        return applicationMaintenanceRepository.findByCodeIn(applicationCodes)
                .orElse(Collections.emptyList())
                .stream()
                .map(app -> new ApplicationRoleResDto(
                        app.getDescription(),
                        app.getCode(),
                        app.getPortalAppUrl()))
                .toList();
    }
}
