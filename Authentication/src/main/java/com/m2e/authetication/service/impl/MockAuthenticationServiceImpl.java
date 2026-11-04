package com.m2e.authetication.service.impl;

import com.m2e.authetication.common.Result;
import com.m2e.authetication.consts.*;
import com.m2e.authetication.dto.CheckUserStatusRespDto;
import com.m2e.authetication.dto.common.ApiResponse;
import com.m2e.authetication.dto.common.CommonResponse;
import com.m2e.authetication.dto.common.ErrorResponse;
import com.m2e.authetication.dto.hardtokenotp.VerifyHardtokenOtpReqDto;
import com.m2e.authetication.dto.login.*;
import com.m2e.authetication.service.Code200Processor;
import com.m2e.model.sso.audit.SystemProvider;
import com.m2e.model.sso.base.CfoLoginHistory;
import com.m2e.model.sso.base.Corp;
import com.m2e.model.sso.base.CorpUser;
import com.m2e.model.sso.base.ErrorMaintenance;
import com.m2e.utils.jwtutils.dto.UserAndCorp;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@RequiredArgsConstructor
@ConditionalOnProperty(name = "m2e.implementation", havingValue = "performance-test")
@Service
@Slf4j
public class MockAuthenticationServiceImpl extends AuthenticationServiceImpl {
    @Value("${bypass.s2u:false}")
    private boolean bypassS2u;

    private final MockMobileServiceImpl mockMobileService;
    private final MobileServiceImpl realMobileService;

    @SneakyThrows
    @Transactional
    @Override
    public ApiResponse<?> login(LoginRequestDto loginRequest, HttpServletRequest httpServletRequest) {
        log.info("login Req:>{}", utilityFunctions.convertJSONtoString(loginRequest));
        LoginResponseDto loginResponse = new LoginResponseDto();
        ApiResponse<LoginResponseDto> apiResponse = new ApiResponse<>();

        QueryUserProfileResponse userProfile;
        VerifySimpleLoginResponse simpleLoginResponse;
        OffsetDateTime offset = OffsetDateTime.now();

        if (bypassS2u) {
            String mockQueryUserProfileKey = "mockQueryUserProfile";
            String redisKey = redisHelper.createCacheKey(mockQueryUserProfileKey, loginRequest.getUserId());
            userProfile = redisHelper.getFromCache(redisKey, QueryUserProfileResponse.class);
            if (userProfile == null) {
                log.info("Redis () for QueryUserProfile is null: {}", redisKey);
                userProfile = rcasService.queryUserProfile(loginRequest.getUserId(), loginRequest.getCorpId(), httpServletRequest);
                redisHelper.save(redisKey, userProfile, 30, TimeUnit.MINUTES);
            }
            simpleLoginResponse = rcasService.rcasVerifySimpleLogin(loginRequest, userProfile, httpServletRequest);
        } else {
            userProfile = rcasService.queryUserProfile(loginRequest.getUserId(), loginRequest.getCorpId(), httpServletRequest);
            simpleLoginResponse = rcasService.rcasVerifySimpleLogin(loginRequest, userProfile, httpServletRequest);
        }

        if (simpleLoginResponse == null) {
            log.error("Error code {}: {}", BizErrorCode.CFOAUTH1028.getValue(), BizErrorCode.CFOAUTH1028.getDescription());
            apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1028.getValue()));
            return apiResponse;
        }

        CheckUserStatusRespDto isAllowToLogin = checkUserStatus(simpleLoginResponse, offset, loginRequest, userProfile, httpServletRequest);

        if (isAllowToLogin.getErrorCode() != null &&
                !BizErrorCode.CFOAUTH1001.getValue().equals(isAllowToLogin.getErrorCode())) {

            log.error("User is not allow to login: {}", isAllowToLogin);

            ApiResponse<RedirectLoginRespDto> errorApiResponse = new ApiResponse<>();
            errorApiResponse.setMsgHeader(new ErrorResponse(isAllowToLogin.getErrorCode()));

            if (isAllowToLogin.getRedirectLoginRespDto() != null) {
                errorApiResponse.setMsgBody(isAllowToLogin.getRedirectLoginRespDto());
            }

            if (isAllowToLogin.getCfoLoginHistory() != null) {
                publishCfoLoginHistory(isAllowToLogin.getCfoLoginHistory());
            }

            log.info("login Res:>{}", utilityFunctions.convertJSONtoString(apiResponse));
            return errorApiResponse;
        }

        CorpUser corpUser = isAllowToLogin.getCorpUser();
        Corp corp = corpUser.getCorporation();
        var jwt = isAllowToLogin.getAccessToken();
        var refreshToken = isAllowToLogin.getRefreshToken();

        if (corp.getCorpStatus() == null || !UserStatus.ACTIVE.getDescription().equalsIgnoreCase(corp.getCorpStatus().getCode())) {
            log.info("The main company is being not Active");

            ErrorMaintenance errorMaintenance = fetchErrorMaintenance(ErrMaintCode.LT27.name(), simpleLoginResponse.getResponseCode());
            CfoLoginHistory loginHistory = isAllowToLogin.getCfoLoginHistory();
            loginHistory.setError(errorMaintenance);

            String clientIp = utilityFunctions.getRemoteIpAddr(httpServletRequest);
            loginHistory.setRemoteIp(clientIp);

            publishCfoLoginHistory(loginHistory);

            apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1019.getValue()));
            return apiResponse;
        }

        Result<String, Exception>  result = Code200Processor.getDefaultResult(simpleLoginResponse.getResponseCode());

        if (RcasLoginStatusCode.getPositiveCaseCodes().contains(simpleLoginResponse.getResponseCode())) {

            result = Code200Processor.of(simpleLoginResponse.getResponseCode(), simpleLoginResponse.getPasswordAgeRemaining());

            if (BizErrorCode.CFOAUTH1025.getValue().equals(result.getData())) {
                ErrorMaintenance errorMaintenance = fetchErrorMaintenance(ErrMaintCode.LT18.name(), simpleLoginResponse.getResponseCode());
                CfoLoginHistory loginHistory = isAllowToLogin.getCfoLoginHistory();
                loginHistory.setError(errorMaintenance);
                loginHistory.setRemoteIp(utilityFunctions.getRemoteIpAddr(httpServletRequest));
                publishCfoLoginHistory(loginHistory);
            }

            //check if there is existing login history for user and set log off time
            Optional<CfoLoginHistory> oldCfoLoginHistory =
                    cfoLoginHistoryRepository.findFirstByUserIdAndSessionIdIsNotNullOrderByLoginTimeDesc(corpUser.getUserId());
            if (oldCfoLoginHistory.isPresent() && oldCfoLoginHistory.get().getLogoffTime() == null) {
                CfoLoginHistory loginHistory = oldCfoLoginHistory.get();
                loginHistory.setLogoffTime(offset);

                String clientIp = utilityFunctions.getRemoteIpAddr(httpServletRequest);
                loginHistory.setRemoteIp(clientIp);
                publishCfoLoginHistory(loginHistory);
            }

            loginResponse = constructLoginResponseDto(corpUser, jwt, refreshToken, userProfile, simpleLoginResponse,
                    corpUser.getCorporation().getCorpId(), corpUser.getCorporation().getCorpLongName(), true);
            if (loginResponse == LoginResponseDto.DEFAULT_INSTANCE) {
                log.error("Generate Push failed for userId: {}", corpUser.getUserId());
                apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1047.getValue()));
                return apiResponse;
            }

            corpUser.setLastLogon(offset);
            corpUser.setTokenExpireDt(offset.plus(jwtUtil.getRefreshExpirationTime(), ChronoUnit.MILLIS));
            corpUser.setUpdatedDate(offset);
            corpUser.setUpdatedTimeStamp(Instant.now());
            corpUserRepository.save(corpUser);

            updateUserToken(jwt, refreshToken);

            String corpId = corpUser.getCorporation() != null ? corpUser.getCorporation().getCorpId() : "";
            String redisKey = redisHelper.createCacheKey(LOGIN_RSPN, corpUser.getUserId() + "_" + corpId);
            redisHelper.deleteCacheByKey(redisKey);
            redisHelper.save(redisKey, loginResponse);

            String tokenForEntitlement = jwtUtil.BEARER + jwt;

            // Save product, acct product entitlement to cache
            accountProductEntitlementService.saveEntitlementToCache(jwtUtil.extractUserIdAndCorpId(tokenForEntitlement));
        }

        if (result.isAnError())
            log.error(result.getData());
        else
            apiResponse.setMsgHeader(new ErrorResponse(result.getData()));

        apiResponse.setMsgBody(loginResponse);

        log.info("login Res:>{}", utilityFunctions.convertJSONtoString(apiResponse));
        return apiResponse;
    }

    @SneakyThrows
    @Override
    public ApiResponse<?> validateHardtokenOtp(String auth, VerifyHardtokenOtpReqDto req, HttpServletRequest httpServletRequest) {
        log.info("validateHardtokenOtp Req:>{}", utilityFunctions.convertJSONtoString(req));

        UserAndCorp userAndCorp = jwtUtil.extractUserIdAndCorpId(auth);

        if (bypassS2u) {
            return handleBypassFlow(userAndCorp, auth, req, httpServletRequest);
        }

        QueryUserProfileResponse userProfile = rcasService.queryUserProfile(userAndCorp.getUserId(), httpServletRequest);
        CommonResponse validateHardtokenOtpRes = rcasService.rcasValidateHardToken(userAndCorp.getCorpId(), userAndCorp.getUserId(), req.getToken(), httpServletRequest);

        if (BizErrorCode.CFOAUTH1002.getValue().equals(validateHardtokenOtpRes.getResponseCode())) {
            return handleSuccessfulValidateHardToken(userAndCorp, userProfile, auth, req, httpServletRequest);
        }

        validateHardTokenAuditLog(userAndCorp.getUserId(), userProfile, validateHardtokenOtpRes.getResponseCode(), auth, httpServletRequest);
        return maxAttemptS2uOrHardtokenOtp(userAndCorp.getUserId(), userAndCorp.getCorpId(), validateHardtokenOtpRes.getResponseCode(), httpServletRequest);
    }

    private ApiResponse handleBypassFlow(UserAndCorp userAndCorp, String auth, VerifyHardtokenOtpReqDto req, HttpServletRequest httpServletRequest) {

        String mockQueryUserProfileKey = "mockQueryUserProfile";
        String redisKey = redisHelper.createCacheKey(mockQueryUserProfileKey, userAndCorp.getUserId());
        QueryUserProfileResponse userProfile = redisHelper.getFromCache(redisKey, QueryUserProfileResponse.class);

//        QueryUserProfileResponse userProfile = rcasService.queryUserProfile(userAndCorp.getUserId(), httpServletRequest);
        return handleSuccessfulValidateHardToken(userAndCorp, userProfile, auth, req, httpServletRequest);
    }

    @SneakyThrows
    private CheckUserStatusRespDto checkUserStatus(VerifySimpleLoginResponse simpleLoginResponse, OffsetDateTime offset,
                                                   LoginRequestDto loginRequest, QueryUserProfileResponse userProfile, HttpServletRequest httpServletRequest) {
        log.info("checkUserStatus executing for userId: {}", loginRequest.getUserId());

        CheckUserStatusRespDto response = new CheckUserStatusRespDto();
        String responseCode = simpleLoginResponse.getResponseCode();
        RcasLoginStatusCode userStatusCode = RcasLoginStatusCode.fromCode(responseCode);

        if (userStatusCode == RcasLoginStatusCode.DEFAULT) {
            handleNullRcasLoginStatusCode(response, responseCode);
            return response;
        }

        ErrorMaintenance errorMaintenance = fetchErrorMaintenance(userStatusCode.getErrorStatusCode().name(), responseCode);
        CorpUser corpUser = corpUserRepository.findByUserIdAndIsDeletedAndIsDeactivated(loginRequest.getUserId(), false, false).orElse(null);

        // Handle negative case codes
        if (RcasLoginStatusCode.getNegativeCaseCodes().contains(responseCode)) {
            handleNegativeCaseCodes(response, userStatusCode, simpleLoginResponse, corpUser, offset, errorMaintenance,
                    loginRequest.getUserId(), httpServletRequest);
            return response;
        }

        // check cooling period
        if (corpUser != null) {
            if (bypassS2u) {
                if (mockMobileService.getCoolingPeriod(loginRequest.getUserId(), corpUser.getCorporation().getCorpId())) {
                    response.setErrorCode(BizErrorCode.CFOAUTH1008.getValue());
                    return response;
                }
            } else {
                if (realMobileService.getCoolingPeriod(loginRequest.getUserId(), corpUser.getCorporation().getCorpId())) {
                    response.setErrorCode(BizErrorCode.CFOAUTH1008.getValue());
                    return response;
                }
            }
        }

        List<String> roles = TokenIndicator.SOFT_TOKEN.getValue().equals(userProfile.getTokenIndi())
                ? List.of(JWTokenRole.PRE_2FA.name())
                : List.of(JWTokenRole.USER.name());

        var jwt = jwtUtil.generateAccessToken(userProfile.getUserID(), userProfile.getCompanyID(), userProfile.getCompanyID(), true, roles);
        long timeout = jwtUtil.returnTimeOutValue(SecurityPolicyMaint.AUTH_POLICIES_ABSOLUTE_SESSION_TIMEOUT.getCode());
        var refreshToken = jwtUtil.generateRefreshToken(userProfile.getUserID(), timeout);

        // Update history
        String clientIp = utilityFunctions.getRemoteIpAddr(httpServletRequest);
        SystemProvider systemProvider = (corpUser == null)
                ? systemProviderRepository.findByCode(RCASLoginProvider.fromName(userProfile.getProvider()).getProvider())
                : corpUser.getSystemProvider();
        CfoLoginHistory cfoLoginHistory = cfoLoginHistoryMapper.mapToNewCfoLoginHistory(errorMaintenance, corpUser,
                userProfile.getUserID(), systemProvider, null, null, clientIp);

        // Handle cases for non-onboard user
        if (corpUser == null) {
            handleNoCorpUser(response, userProfile, jwt, refreshToken, simpleLoginResponse, cfoLoginHistory, httpServletRequest);
            return response;
        }

        // Update user status
        updateUserStatus(simpleLoginResponse.getUserStatus().toString(), corpUser, offset);

        response.setErrorCode(BizErrorCode.CFOAUTH1001.getValue());
        response.setCorpUser(corpUser);
        response.setCfoLoginHistory(cfoLoginHistory);
        response.setAccessToken(jwt);
        response.setRefreshToken(refreshToken);

        // Publish login history
//        utilityFunctions.publishCfoLoginHistory(cfoLoginHistory);
        return response;
    }
}
