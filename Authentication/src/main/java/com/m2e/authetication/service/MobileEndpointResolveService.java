package com.m2e.authetication.service;

import com.m2e.authetication.consts.S2uAction;
import com.m2e.authetication.dto.mobile.MobileConfig;
import com.m2e.authetication.dto.mobile.MobileEndpointDTO;
import com.m2e.authetication.repository.CorpUserRepository;
import com.m2e.model.sso.base.CorpUser;
import com.m2e.utils.jwtutils.dto.UserAndCorp;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class MobileEndpointResolveService {

    private final MobileConfig mobileConfig;
    private final CorpUserRepository userRepository;

    public String resolveMobileUrl(S2uAction action, final UserAndCorp userAndCorp) {
        Boolean isConvergence  = getCorpUserState(userAndCorp);
        MobileEndpointDTO endpoint = isConvergence ? mobileConfig.getConvergence() : mobileConfig.getBau();

        return switch (action) {
            case COOLING_PERIOD -> endpoint.getCoolingPeriodUrl();
            default -> throw new IllegalArgumentException("Unsupported S2U action: " + action);
        };
    }

    private Boolean getCorpUserState(final UserAndCorp userAndCorp) {
        Optional<CorpUser> corpUserDataHolder = userRepository.findByUserIdAndIsDeletedAndIsDeactivated(userAndCorp.getUserId(), false, false);

        return corpUserDataHolder.isPresent();
    }

}