package com.m2e.authetication.service.impl;

import com.m2e.authetication.consts.TokenIndicator;
import com.m2e.authetication.dto.login.ApplicationListRespDto;
import com.m2e.authetication.dto.login.LoginRequestDto;
import com.m2e.authetication.dto.login.QueryUserProfileResponse;
import com.m2e.authetication.dto.login.VerifySimpleLoginResponse;
import com.m2e.authetication.repository.CorpUserRepository;
import com.m2e.authetication.service.CommonService;
import com.m2e.model.sso.base.CorpUser;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@ConditionalOnProperty(name = "m2e.implementation", havingValue = "performance-test")
@RequiredArgsConstructor
@Slf4j
@Service
public class MockRCASServiceImpl extends RCASServiceImpl {

    private static final String LOG_PREFIX = "[MockRcasService]";

    private static final Marker RCAS_MARKER = MarkerFactory.getMarker("MOCK_RCAS_SERVICE");

    private final CorpUserRepository corpUserRepository;
    private final CommonService commonService;

    @Override
    public QueryUserProfileResponse queryUserProfile(String userId, HttpServletRequest request) {
        return queryUserProfile(userId, null, request);
    }

    @Override
    public QueryUserProfileResponse queryUserProfile(String userId, String companyId, HttpServletRequest request) {
        log.info(RCAS_MARKER, "{} [queryUserProfile] [START] [userId={}, companyId={}]", LOG_PREFIX, userId, companyId);

        CorpUser corpUser = corpUserRepository.findByUserIdAndIsDeletedAndIsDeactivated(userId, false, false).orElse(null);
        ApplicationListRespDto applicationList = commonService.getApplicationList(corpUser);

        QueryUserProfileResponse userProfileResponse = new QueryUserProfileResponse();
        userProfileResponse.setApplication(applicationList.getApplicationList());
        userProfileResponse.setCompanyID(corpUser.getCorporation().getCorpId());
        userProfileResponse.setCountryCode(corpUser.getCountry().getCode());
        userProfileResponse.setMobileNo(corpUser.getMobileNumber());
        userProfileResponse.setProvider(corpUser.getSystemProvider().getDescription().toUpperCase());
        userProfileResponse.setTokenIndi(TokenIndicator.valueOf(corpUser.getLevel2AuthMethod().getCode()).getValue());
        userProfileResponse.setUserID(userId);
        userProfileResponse.setIcPassport("");
        userProfileResponse.setUserName(corpUser.getUserName());
        userProfileResponse.setUserStatus(corpUser.getUserStatus().getDescription());
        userProfileResponse.setResponseCode("0");
        userProfileResponse.setEmail(corpUser.getEmail());
        userProfileResponse.setAuthMode("");

        return userProfileResponse;
    }

    @Override
    public VerifySimpleLoginResponse rcasVerifySimpleLogin(LoginRequestDto loginRequest, QueryUserProfileResponse userProfile, HttpServletRequest request) {
        log.info(RCAS_MARKER, "{} [rcasVerifySimpleLogin] [START] [Request: userId={}]", LOG_PREFIX, loginRequest.getUserId());

        VerifySimpleLoginResponse verifySimpleLoginResponse = new VerifySimpleLoginResponse();
        verifySimpleLoginResponse.setUserId(userProfile.getUserID());
        verifySimpleLoginResponse.setCompanyId(loginRequest.getCorpId());
        verifySimpleLoginResponse.setDeviceId("");
        verifySimpleLoginResponse.setEmail(userProfile.getEmail());
        verifySimpleLoginResponse.setApplicationId(userProfile.getApplication());
        verifySimpleLoginResponse.setPasswordAgeRemaining("");
        verifySimpleLoginResponse.setTokenIndi(userProfile.getTokenIndi());
        verifySimpleLoginResponse.setUserStatus(userProfile.getUserStatus());
        verifySimpleLoginResponse.setResponseCode("0");

        return verifySimpleLoginResponse;
    }
}
