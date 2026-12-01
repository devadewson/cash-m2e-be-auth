package com.m2e.authetication.service.impl;

import com.m2e.authetication.common.Result;
import com.m2e.authetication.consts.*;
import com.m2e.authetication.dto.hardtokenotp.CheckOnboardResult;
import com.m2e.authetication.dto.CheckUserStatusRespDto;
import com.m2e.authetication.dto.forgotpassword.FogotPasswordResDto;
import com.m2e.authetication.dto.activateuser.ActivateUserReqDto;
import com.m2e.authetication.dto.changepassword.ChangePasswordRequest;
import com.m2e.authetication.dto.changepassword.ChangePasswordResponseDto;
import com.m2e.authetication.dto.common.*;
import com.m2e.authetication.dto.forgotpassword.ForgotPasswordReqDto;
import com.m2e.authetication.dto.generatemobiletoken.GenerateMobileTokenReq;
import com.m2e.authetication.dto.generatemobiletoken.GenerateMobileTokenResp;
import com.m2e.authetication.dto.hardtokenotp.ValidateHardTokenRedirectRes;
import com.m2e.authetication.dto.hardtokenotp.ValidateHardTokenRes;
import com.m2e.authetication.dto.hardtokenotp.VerifyHardtokenOtpReqDto;
import com.m2e.authetication.dto.login.*;
import com.m2e.authetication.dto.login.SecretQuestionDto;

import com.m2e.authetication.dto.refreshtoken.RefreshTokenReq;
import com.m2e.authetication.dto.refreshtoken.RefreshTokenResp;
import com.m2e.authetication.dto.regeneratetoken.RegenerateTokenReq;
import com.m2e.authetication.dto.regeneratetoken.RegenerateTokenResp;
import com.m2e.authetication.dto.s2u.S2UBaseRespDto;
import com.m2e.authetication.dto.secretquestion.*;
import com.m2e.authetication.dto.verifyserial.ValidateHardtokenSerialReqDto;
import com.m2e.authetication.consts.RCASLoginProvider;
import com.m2e.authetication.exception.ResourceNotFoundException;
import com.m2e.authetication.mapper.CfoLoginHistoryMapper;
import com.m2e.authetication.mapper.RedirectLoginRespMapper;
import com.m2e.authetication.repository.*;
import com.m2e.authetication.service.*;
import com.m2e.authetication.util.UtilityFunctions;
import com.m2e.model.sso.audit.SystemProvider;
import com.m2e.model.sso.base.*;
import com.m2e.utils.redis.helper.RedisHelper;
import com.m2e.utils.jwtutils.JwtUtil;
import com.m2e.utils.jwtutils.dto.UserAndCorp;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import com.fasterxml.jackson.databind.JsonNode;
import java.time.Duration;
import reactor.core.publisher.Mono;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import com.m2e.authetication.service.JitUserProvisioningService;
import java.util.*;

@RequiredArgsConstructor
@ConditionalOnProperty(name = "m2e.implementation", havingValue = "production", matchIfMissing = true)
@Service
@Slf4j
public class AuthenticationServiceImpl implements AuthenticationService {

    @Value("${m2e.timeout.idle}")
    private String idleTimeout;

    @Value("${m2e.timeout.session}")
    private String sessionTimeout;

    // @Value("${m2e.integration.notificationProcessing.url}")
    // private String notificationUrl;
    // @Value("${m2e.integration.notificationProcessing.uri}")
    // private String notificationUri;

    @Autowired
    UtilityFunctions utilityFunctions;

    @Autowired
    RedisHelper redisHelper;

    @Autowired
    JwtUtil jwtUtil;

    @Autowired
    RCASService rcasService;

    @Autowired
    MobileServiceImpl mobileService;

    @Autowired
    CommonService commonService;

    @Autowired
    TransactionalService transactionalService;

    @Autowired
    CheckOnboardedService checkOnboardedService;

    @Autowired
    ResetPasswordJourneyValidClearance resetPasswordJourneyValidClearance;

    @Autowired
    AccountProductEntitlementService accountProductEntitlementService;

    @Autowired
    Secure2uService secure2uService;

    @Autowired
    CfoLoginHistoryMapper cfoLoginHistoryMapper;

    @Autowired
    RedirectLoginRespMapper redirectLoginRespMapper;

    @Autowired
    CorpUserRepository corpUserRepository;

    @Autowired
    CfoLoginHistoryRepository cfoLoginHistoryRepository;

    @Autowired
    TblMtAuthMtdRespository tblMtAuthMtdRespository;

    @Autowired
    CorpUserTokenRepository corpUserTokenRepository;

    @Autowired
    SystemProviderRepository systemProviderRepository;

    @Autowired
    UserAttemptCountRepository userAttemptCountRepository;

    @Autowired
    SecurityPolicyMaintenanceRepository securityPolicyMaintenanceRepository;

    @Autowired
    UserStatusMaintenanceRepository userStatusMaintenanceRepository;

    @Autowired
    CorpRepository corpRepository;

    @Autowired
    ErrorMaintenanceRepository errorMaintenanceRepository;

    @Autowired
    JitUserProvisioningService jitUserProvisioningService;

    @Autowired
    CFORedisCacheService cfoRedisCacheService;

    @Autowired
    ApiClientCallService apiClientCallService;

    @Value("${sso.validateToken.url}")
    private String validateTokenUrl;

    @Value("${sso.token.appId}")
    private String appId;

    @Value("${sso.validateToken.timeout-seconds:15}")
    private long matsVerifyTimeoutSeconds;

    private static final java.net.http.HttpClient MATS_HTTP_CLIENT = java.net.http.HttpClient.newBuilder()
            .version(java.net.http.HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    @Autowired
    private RcmsUserRepository rcmsUserRepository;

    public static final String LOGIN_RSPN = "LOGIN_RSPN";

    protected void publishCfoLoginHistory(CfoLoginHistory cfoLoginHistory) {
        if (cfoLoginHistory == null) {
            return;
        }

        log.info("MQ disabled; skipping CFO login history publish for userId={}", cfoLoginHistory.getUserId());
    }

    @SneakyThrows
    @Override
    public ApiResponse<?> login(LoginRequestDto loginRequest, HttpServletRequest httpServletRequest) {
        log.info("login Req:>{}", utilityFunctions.convertJSONtoString(loginRequest));
        LoginResponseDto loginResponse = new LoginResponseDto();
        ApiResponse<LoginResponseDto> apiResponse = new ApiResponse<>();

        QueryUserProfileResponse userProfile = rcasService.queryUserProfile(loginRequest.getUserId(),
                loginRequest.getCorpId(), httpServletRequest);
        VerifySimpleLoginResponse simpleLoginResponse = rcasService.rcasVerifySimpleLogin(loginRequest, userProfile,
                httpServletRequest);
        OffsetDateTime offset = OffsetDateTime.now();

        if (simpleLoginResponse == null) {
            log.error("Error code {}: {}", BizErrorCode.CFOAUTH1028.getValue(),
                    BizErrorCode.CFOAUTH1028.getDescription());
            apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1028.getValue()));
            return apiResponse;
        }

        CheckUserStatusRespDto isAllowToLogin = checkUserStatus(simpleLoginResponse, offset, loginRequest, userProfile,
                httpServletRequest);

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

            log.info("login Res:>{}", utilityFunctions.convertJSONtoString(errorApiResponse));
            return errorApiResponse;
        }

        CorpUser corpUser = isAllowToLogin.getCorpUser();
        Corp corp = corpUser != null ? corpUser.getCorporation() : null;
        var jwt = isAllowToLogin.getAccessToken();
        var refreshToken = isAllowToLogin.getRefreshToken();

        if (corp != null && (corp.getCorpStatus() == null
                || !UserStatus.ACTIVE.getDescription().equalsIgnoreCase(corp.getCorpStatus().getCode()))) {
            log.info("The main company is being not Active");

            ErrorMaintenance errorMaintenance = fetchErrorMaintenance(ErrMaintCode.LT27.name(),
                    simpleLoginResponse.getResponseCode());
            CfoLoginHistory loginHistory = isAllowToLogin.getCfoLoginHistory();
            loginHistory.setError(errorMaintenance);

            String clientIp = utilityFunctions.getRemoteIpAddr(httpServletRequest);
            loginHistory.setRemoteIp(clientIp);

            publishCfoLoginHistory(loginHistory);

            apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1019.getValue()));
            return apiResponse;
        }

        Result<String, Exception> result = Code200Processor.getDefaultResult(simpleLoginResponse.getResponseCode());

        if (RcasLoginStatusCode.getPositiveCaseCodes().contains(simpleLoginResponse.getResponseCode())) {
            result = handleLoginResetPassword(simpleLoginResponse, isAllowToLogin.getCfoLoginHistory(),
                    httpServletRequest);

            // check if there is existing login history for user and set log off time
            Optional<CfoLoginHistory> oldCfoLoginHistory = cfoLoginHistoryRepository
                    .findFirstByUserIdAndSessionIdIsNotNullOrderByLoginTimeDesc(corpUser.getUserId());
            if (oldCfoLoginHistory.isPresent() && oldCfoLoginHistory.get().getLogoffTime() == null) {
                CfoLoginHistory loginHistory = oldCfoLoginHistory.get();
                loginHistory.setLogoffTime(offset);

                String clientIp = utilityFunctions.getRemoteIpAddr(httpServletRequest);
                loginHistory.setRemoteIp(clientIp);
                publishCfoLoginHistory(loginHistory);
            }

            // SEMENTARA: companyId di response login = corpId di JWT (perusahaan dari RCAS saat login),
            // supaya FE (PortalHeader) cocok dengan hasil subscriber-link-company-list.
            String corpId = (userProfile.getCompanyID() != null && !userProfile.getCompanyID().isBlank())
                    ? userProfile.getCompanyID()
                    : ((corpUser != null && corpUser.getCorporation() != null)
                        ? corpUser.getCorporation().getCorpId()
                        : null);
            Corp loginCorp = (corpId != null) ? corpRepository.findByCorpId(corpId) : null;
            String corpLongName;
            if (loginCorp != null) {
                corpLongName = loginCorp.getCorpLongName();
            } else if (corpUser != null && corpUser.getCorporation() != null
                    && corpUser.getCorporation().getCorpId().equals(corpId)) {
                corpLongName = corpUser.getCorporation().getCorpLongName();
            } else {
                corpLongName = corpId;
            }
            log.info("Login response company: userId={}, corpId={}, corpLongName={}",
                    userProfile.getUserID(), corpId, corpLongName);

            loginResponse = constructLoginResponseDto(corpUser, jwt, refreshToken, userProfile, simpleLoginResponse,
                    corpId, corpLongName, true);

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
            flushUserCache(corpUser.getUserId());

            String redisKey = redisHelper.createCacheKey(LOGIN_RSPN, corpUser.getUserId() + "_" + corpId);
            redisHelper.deleteCacheByKey(redisKey);
            redisHelper.save(redisKey, loginResponse);

            String tokenForEntitlement = jwtUtil.BEARER + jwt;

            // Save product, acct product entitlement to cache
            accountProductEntitlementService
                    .saveEntitlementToCache(jwtUtil.extractUserIdAndCorpId(tokenForEntitlement));
        }

        if (result.isAnError()) {
            log.error(result.getData());
        } else {
            apiResponse.setMsgHeader(new ErrorResponse(result.getData()));
        }

        apiResponse.setMsgBody(loginResponse);

        log.info("login Res:>{}", utilityFunctions.convertJSONtoString(apiResponse));
        return apiResponse;
    }

    private void flushUserCache(String userId) {
        String keyPattern = redisHelper.buildCacheKey(userId, "*", "*");
        redisHelper.deleteCachesWithPattern(keyPattern);
    }

    private Result<String, Exception> handleLoginResetPassword(VerifySimpleLoginResponse simpleLoginResponse,
            CfoLoginHistory cfoLoginHistory, HttpServletRequest httpServletRequest) {
        Result<String, Exception> result = Code200Processor.of(simpleLoginResponse.getResponseCode(),
                simpleLoginResponse.getPasswordAgeRemaining());

        if (BizErrorCode.CFOAUTH1025.getValue().equals(result.getData())) {
            ErrorMaintenance errorMaintenance = fetchErrorMaintenance(ErrMaintCode.LT18.name(),
                    simpleLoginResponse.getResponseCode());
            cfoLoginHistory.setError(errorMaintenance);
            cfoLoginHistory.setRemoteIp(utilityFunctions.getRemoteIpAddr(httpServletRequest));
            publishCfoLoginHistory(cfoLoginHistory);
        }

        return result;

    }

    private S2UBaseRespDto callS2u(String jwt, String country) {
        return secure2uService.callGeneratePush(jwt, country);
    }

    public LoginResponseDto constructLoginResponseDto(CorpUser corpUser, String jwt, String refreshToken,
            QueryUserProfileResponse userProfile, VerifySimpleLoginResponse simpleLoginResponse,
            String corpId, String corpName, boolean isLogin) {
        LoginResponseDto loginResponse = new LoginResponseDto();

        if (isLogin && TokenIndicator.SOFT_TOKEN.getValue().equals(userProfile.getTokenIndi())) {
            String countryCode = corpUser.getCountry() != null ? corpUser.getCountry().getCode() : "ID";
            S2UBaseRespDto pushResp = callS2u(jwt, countryCode);
            if (pushResp == null || pushResp == S2UBaseRespDto.DEFAULT_INSTANCE) {
                return LoginResponseDto.DEFAULT_INSTANCE;
            }

            loginResponse.setS2u(pushResp);
        }

        List<SecurityPolicyMaintenance> securityPolicyMaintenances = securityPolicyMaintenanceRepository
                .findByCategoryAndCodeIn(SecurityPolicyMaint.AUTH_POLICIES_IDLE_SESSION_TIMEOUT.getCategory(),
                        Arrays.asList(
                                SecurityPolicyMaint.AUTH_POLICIES_IDLE_SESSION_TIMEOUT.getCode(),
                                SecurityPolicyMaint.AUTH_POLICIES_IDLE_SESSION_TIMEOUT_GRACE_PERIOD.getCode(),
                                SecurityPolicyMaint.AUTH_POLICIES_ABSOLUTE_SESSION_TIMEOUT.getCode(),
                                SecurityPolicyMaint.AUTH_POLICIES_ABSOLUTE_TIMEOUT_GRACE_PERIOD.getCode(),
                                SecurityPolicyMaint.AUTH_POLICIES_JWT_TOKEN_TIMEOUT.getCode()))
                .orElse(null);

        String resolvedUserId = (corpUser != null && StringUtils.hasText(corpUser.getUserId()))
                ? corpUser.getUserId()
                : (userProfile != null && StringUtils.hasText(userProfile.getUserID())
                        ? userProfile.getUserID()
                        : (simpleLoginResponse != null ? simpleLoginResponse.getUserId() : null));
        loginResponse.setUserId(resolvedUserId);

        if (simpleLoginResponse != null) {
            loginResponse.setUserStatus(simpleLoginResponse.getUserStatus());
            loginResponse.setUserName(simpleLoginResponse.getUserId());
            loginResponse.setTokenId(simpleLoginResponse.getTokenIndi());
            loginResponse.setEmail(simpleLoginResponse.getEmail());
            loginResponse.setApplicationId(
                    StringUtils.hasText(simpleLoginResponse.getApplicationId())
                            ? simpleLoginResponse.getApplicationId()
                            : (userProfile != null ? userProfile.getApplication() : null));
        } else {
            loginResponse.setUserStatus(userProfile.getUserStatus());
            loginResponse.setUserName(userProfile.getUserName());
            loginResponse.setTokenId(userProfile.getTokenIndi());
            loginResponse.setEmail(userProfile.getEmail());
            loginResponse.setApplicationId(userProfile != null ? userProfile.getApplication() : null);
        }

        if (corpUser.getCountry() != null) {
            loginResponse.setCountryCd(corpUser.getCountry().getCode());
        } else if (corpUser.getSystemProvider() != null) {
            loginResponse.setCountryCd(corpUser.getSystemProvider().getCode());
        } else {
            loginResponse.setCountryCd("ID");
        }
        loginResponse.setCompanyId(corpId);
        loginResponse.setCompanyName(corpName);
        loginResponse.setIsHomePageExplored(
                corpUser.getIsUserExplored() != null ? corpUser.getIsUserExplored() : LoginResponseDto.NAY);
        loginResponse.setIsAdminPageExplored(
                corpUser.getIsPortalExplored() != null ? corpUser.getIsPortalExplored() : LoginResponseDto.NAY);
        boolean isFirstTime = corpUser.getIsUserExplored() == null
                || !"Y".equalsIgnoreCase(corpUser.getIsUserExplored());
        loginResponse.setFirstTimeLogin(isFirstTime);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy, HH:mm:ss '(GMT'X')'");
        loginResponse.setLastLogin(corpUser.getLastLogon() != null ? corpUser.getLastLogon().format(formatter) : "");

        loginResponse.setRegisteredDate(
                corpUser.getCreatedDate() != null ? corpUser.getCreatedDate().format(formatter) : "");
        loginResponse.setCoolingPeriod(false);
        loginResponse.setIdType(corpUser.getIdType() != null ? corpUser.getIdType().getDescription() : "");
        loginResponse.setIdNumber(corpUser.getIdNumber());
        loginResponse.setMobileNumber(corpUser.getMobileNumber());
        loginResponse.setTimeZone(
                corpUser.getZoneMaintenance() != null ? corpUser.getZoneMaintenance().getDescription() : "");

        loginResponse.setAccessToken(jwt);
        loginResponse.setRefreshToken(refreshToken);

        loginResponse.setIsBDOverviewExplored(
                corpUser.getIsBDOverviewExplored() != null ? corpUser.getIsBDOverviewExplored() : LoginResponseDto.NAY);
        loginResponse.setIsBDDepositExplored(
                corpUser.getIsBDDepositExplored() != null ? corpUser.getIsBDDepositExplored() : LoginResponseDto.NAY);
        loginResponse.setIsBDLoanExplored(
                corpUser.getIsBDLoanExplored() != null ? corpUser.getIsBDLoanExplored() : LoginResponseDto.NAY);
        loginResponse.setIsBDStatementExplored(
                corpUser.getIsBDStatementExplored() != null ? corpUser.getIsBDStatementExplored()
                        : LoginResponseDto.NAY);
        loginResponse.setIsBDAutoFinanceExplored(
                corpUser.getIsBDAutoFinanceExplored() != null ? corpUser.getIsBDAutoFinanceExplored()
                        : LoginResponseDto.NAY);

        loginResponse.setIsBDInvestmentExplored(
                corpUser.getIsBDInvestmentExplored() != null ? corpUser.getIsBDInvestmentExplored()
                        : LoginResponseDto.NAY);
        loginResponse.setIsBDCorporateCardExplored(
                corpUser.getIsBDCorporateCardExplored() != null ? corpUser.getIsBDCorporateCardExplored()
                        : LoginResponseDto.NAY);
        loginResponse.setIsBDTradeExplored(
                corpUser.getIsBDTradeExplored() != null ? corpUser.getIsBDTradeExplored() : LoginResponseDto.NAY);
        loginResponse.setIsBDOtherBankExplored(
                corpUser.getIsBDOtherBankExplored() != null ? corpUser.getIsBDOtherBankExplored()
                        : LoginResponseDto.NAY);

        loginResponse.setIdleTimeout(idleTimeout);
        loginResponse.setSessionTimeout(sessionTimeout);

        securityPolicyMaintenances.stream()
                .filter(Objects::nonNull)
                .forEach(securityPolicyMaintenance -> {
                    if (SecurityPolicyMaint.AUTH_POLICIES_IDLE_SESSION_TIMEOUT.getCode()
                            .equals(securityPolicyMaintenance.getCode())) {
                        loginResponse.setIdleTimeout(securityPolicyMaintenance.getValue());
                    } else if (SecurityPolicyMaint.AUTH_POLICIES_IDLE_SESSION_TIMEOUT_GRACE_PERIOD.getCode()
                            .equals(securityPolicyMaintenance.getCode())) {
                        loginResponse.setIdleTimeoutGracePeriod(securityPolicyMaintenance.getValue());
                    } else if (SecurityPolicyMaint.AUTH_POLICIES_JWT_TOKEN_TIMEOUT.getCode()
                            .equals(securityPolicyMaintenance.getCode())) {
                        loginResponse.setJwtTokenTimeout(securityPolicyMaintenance.getValue());
                    } else if (SecurityPolicyMaint.AUTH_POLICIES_ABSOLUTE_SESSION_TIMEOUT.getCode()
                            .equals(securityPolicyMaintenance.getCode())) {
                        loginResponse.setSessionTimeout(securityPolicyMaintenance.getValue());
                    } else if (SecurityPolicyMaint.AUTH_POLICIES_ABSOLUTE_TIMEOUT_GRACE_PERIOD.getCode()
                            .equals(securityPolicyMaintenance.getCode())) {
                        loginResponse.setSessionTimeoutGracePeriod(securityPolicyMaintenance.getValue());
                    }
                });

        return loginResponse;
    }

    @Override
    public ApiResponse<?> changePassword(
            String auth, ChangePasswordRequest changePasswordRequest, HttpServletRequest httpServletRequest) {
        log.info("changePassword Req:>{}", utilityFunctions.convertJSONtoString(changePasswordRequest));

        ApiResponse<Object> apiResponse = new ApiResponse<>();
        UserAndCorp userAndCorp = jwtUtil.extractUserIdAndCorpId(auth);

        // Takeout restriction: User only allowed to reset password once per day
        /*
         * Optional<UserAttemptCount> userAttemptCountOptional =
         * userAttemptCountRepository
         * .findByUserIdAndTypeAndUpdatedToday(
         * userAndCorp.getUserId(), UserAttemptType.RESET_PASSWORD_SUCCESS.name());
         *
         * if (userAttemptCountOptional.map(uac -> Objects.equals(uac.getCounter(),
         * 1)).orElse(false)) {
         * // return Hitting Maximum Success Request Limit
         * apiResponse.setMsgHeader(new
         * ErrorResponse(BizErrorCode.CFOAUTH1036.getValue()));
         * return apiResponse;
         * }
         */

        Optional<CorpUser> corpUser = corpUserRepository.findByUserId(userAndCorp.getUserId());

        QueryUserProfileResponse userProfile = rcasService.queryUserProfile(
                userAndCorp.getUserId(), userAndCorp.getCorpId(), httpServletRequest);
        log.info("userProfile: {}", userProfile);

        String companyId = (userProfile != null && userProfile.getCompanyID() != null && !userProfile.getCompanyID().isEmpty())
                ? userProfile.getCompanyID()
                : (corpUser.isPresent() && corpUser.get().getCorporation() != null)
                        ? corpUser.get().getCorporation().getCorpId()
                        : userAndCorp.getCorpId();

        CommonResponse changePasswordResponse = rcasService.changeStaticPassword(
                userAndCorp.getUserId(), companyId, changePasswordRequest, httpServletRequest);

        resetPwdAuditLog(
                auth,
                userAndCorp.getUserId(),
                changePasswordResponse.getResponseCode(),
                changePasswordRequest.isSelfChangePwd(),
                corpUser.orElse(null),
                userProfile,
                httpServletRequest);

        if (BizErrorCode.CFOAUTH1002.getValue().equals(changePasswordResponse.getResponseCode())) {
            apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1001.getValue()));

            long timeout = jwtUtil
                    .returnTimeOutValue(SecurityPolicyMaint.AUTH_POLICIES_ABSOLUTE_SESSION_TIMEOUT.getCode());
            List<String> roles = List.of(JWTokenRole.USER.name());

            String newAccessToken = jwtUtil.generateAccessToken(userAndCorp.getUserId(), companyId, companyId, true,
                    roles);
            String newRefreshToken = jwtUtil.generateRefreshToken(userAndCorp.getUserId(), timeout);
            updateUserToken(newAccessToken, newRefreshToken);
            flushUserCache(userAndCorp.getUserId());

            String tokenForEntitlement = jwtUtil.BEARER + newAccessToken;
            accountProductEntitlementService
                    .saveEntitlementToCache(jwtUtil.extractUserIdAndCorpId(tokenForEntitlement));

            ChangePasswordResponseDto responseDto = ChangePasswordResponseDto.builder()
                    .accessToken(newAccessToken)
                    .refreshToken(newRefreshToken)
                    .build();
            apiResponse.setMsgBody(responseDto);
        } else {
            apiResponse.setMsgHeader(new ErrorResponse(changePasswordResponse.getResponseCode()));
        }
        // prepareAndSendNotification(userId, CHANGE_PASSWORD,
        // jwtUtil.extractToken(auth));

        return apiResponse;
    }

    private void resetPwdAuditLog(final String auth, String userId, String responseCode, boolean isSelfChangePwd,
            CorpUser corpUser, QueryUserProfileResponse userProfile, HttpServletRequest httpServletRequest) {
        log.info("resetPwdAuditLog is executing.....: {}, {}", userId, responseCode);

        RcasChangePwdStatusCode userStatusCode = RcasChangePwdStatusCode.fromCode(responseCode);

        SystemProvider systemProvider = (corpUser == null)
                ? systemProviderRepository
                        .findByCode(RCASLoginProvider.fromName(userProfile.getProvider()).getProvider())
                : corpUser.getSystemProvider();
        try {
            ErrorMaintenance errorMaintenance = fetchErrorMaintenance(userStatusCode.getErrorAuditLog(isSelfChangePwd),
                    responseCode);
            String clientIp = utilityFunctions.getRemoteIpAddr(httpServletRequest);
            CfoLoginHistory cfoLoginHistory = cfoLoginHistoryMapper.mapToNewCfoLoginHistory(errorMaintenance, corpUser,
                    userId, systemProvider, auth, null, clientIp);

            publishCfoLoginHistory(cfoLoginHistory);

            logPasswordResetAttempt(userId, userStatusCode.getUserAttemptType().name());
        } catch (Exception ex) {
            log.error("[change-password] user {}, error-message {}", userId, ex.getMessage());
        }
    }

    @Override
    public void logPasswordResetAttempt(String userId, String userAttemptType) {
        log.info("Executing logPasswordResetAttempt for userId: {}, type: {}", userId, userAttemptType);

        Optional<UserAttemptCount> userAttemptCountOptional = userAttemptCountRepository
                .findByUserIdAndTypeAndUpdatedToday(userId, userAttemptType);

        UserAttemptCount userAttemptCount = userAttemptCountOptional.orElseGet(() -> {
            UserAttemptCount newUserAttempt = new UserAttemptCount();
            newUserAttempt.setId(UUID.randomUUID().toString());
            newUserAttempt.setUserId(userId);
            newUserAttempt.setCounter(1);
            newUserAttempt.setType(userAttemptType);
            newUserAttempt.setCreatedDate(OffsetDateTime.now());
            return newUserAttempt;
        });

        if (userAttemptCountOptional.isPresent()) {
            if (!userAttemptType.equals(UserAttemptType.RESET_PASSWORD_SUCCESS.name())) {
                userAttemptCount.setCounter(userAttemptCount.getCounter() + 1);
            }
        }

        userAttemptCount.setUpdatedDate(OffsetDateTime.now());
        userAttemptCountRepository.save(userAttemptCount);
    }

    @Override
    public ApiResponse<?> validateHardtokenSerial(String auth, ValidateHardtokenSerialReqDto validateSerialnoRequest,
            HttpServletRequest httpServletRequest) {
        log.info("validateHardtokenSerial Req:>{}", utilityFunctions.convertJSONtoString(validateSerialnoRequest));
        String userId = jwtUtil.extractUserId(auth);

        corpUserRepository.findByUserIdAndIsDeletedAndIsDeactivated(userId, false, false).orElseThrow(
                () -> new ResourceNotFoundException("Requested UserId Not found in system " + userId));

        ApiResponse<?> apiResponse = new ApiResponse<>();

        CommonResponse validateHardTokenSerialRes = rcasService.validateHardTokenSerial(userId, validateSerialnoRequest,
                httpServletRequest);

        if (BizErrorCode.CFOAUTH1002.getValue().equals(validateHardTokenSerialRes.getResponseCode())) {
            apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1001.getValue()));
        } else {
            apiResponse.setMsgHeader(new ErrorResponse(validateHardTokenSerialRes.getResponseCode()));
        }

        log.info("validateHardtokenSerial Res:>{}", utilityFunctions.convertJSONtoString(apiResponse));
        return apiResponse;
    }

    @SneakyThrows
    @Override
    public ApiResponse<?> validateHardtokenOtp(String auth, VerifyHardtokenOtpReqDto req,
            HttpServletRequest httpServletRequest) {
        log.info("validateHardtokenOtp Req:>{}", utilityFunctions.convertJSONtoString(req));

        UserAndCorp userAndCorp = jwtUtil.extractUserIdAndCorpId(auth);
        QueryUserProfileResponse userProfile = rcasService.queryUserProfile(userAndCorp.getUserId(),
                userAndCorp.getCorpId(), httpServletRequest);
        CommonResponse validateHardtokenOtpRes = rcasService.rcasValidateHardToken(userAndCorp.getCorpId(),
                userAndCorp.getUserId(), req.getToken(), httpServletRequest);

        if (BizErrorCode.CFOAUTH1002.getValue().equals(validateHardtokenOtpRes.getResponseCode())) {
            return handleSuccessfulValidateHardToken(userAndCorp, userProfile, auth, req, httpServletRequest);
        }

        validateHardTokenAuditLog(userAndCorp.getUserId(), userProfile, validateHardtokenOtpRes.getResponseCode(), auth,
                httpServletRequest);
        return maxAttemptS2uOrHardtokenOtp(userAndCorp.getUserId(), userAndCorp.getCorpId(),
                validateHardtokenOtpRes.getResponseCode(),
                httpServletRequest);
    }

    protected ApiResponse handleSuccessfulValidateHardToken(UserAndCorp userAndCorp,
            QueryUserProfileResponse userProfile, String auth,
            VerifyHardtokenOtpReqDto req, HttpServletRequest httpServletRequest) {
        if (req.isLogin()) {
            resetFailedAttempt(userAndCorp.getUserId(), UserAttemptType.S2U_LOGIN_FAILED);
            resetFailedAttempt(userAndCorp.getUserId(), UserAttemptType.LOGIN_FAILED);
        }
        CheckOnboardResult onboardResult = checkOnboardedService.checkOnboard(userAndCorp.getUserId(), userProfile);

        var jwt = jwtUtil.extractRoleAndGenToken(auth, userAndCorp, List.of(JWTokenRole.USER.name()));

        ApiResponse apiResponse = buildApiResponse(onboardResult, jwt, jwtUtil.extractToken(auth));

        if (!req.isLogin()) {
            return apiResponse;
        }

        ErrorMaintenance errorMaintenance = fetchErrorMaintenance(ErrMaintCode.LT01.name(),
                BizErrorCode.CFOAUTH1001.getValue());
        SystemProvider systemProvider = determineSystemProvider(onboardResult, userProfile);

        String token = jwtUtil.extractToken(auth);
        String refreshToken = req.getRefreshToken();
        String clientIp = utilityFunctions.getRemoteIpAddr(httpServletRequest);

        updateUserToken(jwt, req.getRefreshToken());

        publishCfoLoginHistory(
                cfoLoginHistoryMapper.mapToNewCfoLoginHistory(
                        errorMaintenance, onboardResult.getCorpUser(),
                        userAndCorp.getUserId(), systemProvider,
                        token, refreshToken, clientIp));

        return apiResponse;
    }

    private ApiResponse buildApiResponse(CheckOnboardResult onboardResult, String accessToken, String verifyToken) {
        ApiResponse apiResponse = new ApiResponse();
        apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1001.getValue()));

        if (onboardResult.isOnboarded()) {
            apiResponse.setMsgBody(
                    new ValidateHardTokenRes(BizErrorCode.CFOAUTH1001.getValue(), accessToken, verifyToken));
        } else {
            ValidateHardTokenRedirectRes redirectResponse = new ValidateHardTokenRedirectRes();
            String redirectCode = onboardResult.getApplicationRoles().size() > 1
                    ? BizErrorCode.CFOAUTH1046.getValue()
                    : BizErrorCode.CFOAUTH1045.getValue();
            redirectResponse.setIsRedirectStatus(redirectCode);
            redirectResponse.setApplicationList(onboardResult.getApplicationRoles());
            redirectResponse.setAccessToken(accessToken);
            redirectResponse.setVerifyToken(verifyToken);
            apiResponse.setMsgBody(redirectResponse);
        }

        return apiResponse;
    }

    private SystemProvider determineSystemProvider(CheckOnboardResult onboardResult,
            QueryUserProfileResponse userProfile) {
        if (onboardResult.getCorpUser() != null) {
            return onboardResult.getCorpUser().getSystemProvider();
        }
        RCASLoginProvider providerEnum = RCASLoginProvider.fromName(userProfile.getProvider());
        return systemProviderRepository.findByCode(providerEnum.getProvider());
    }

    @Override
    public void validateHardTokenAuditLog(String userId, QueryUserProfileResponse userProfile, String responseCode,
            String auth, HttpServletRequest httpServletRequest) {
        log.info("AuditLog for User [{}] with ResponseCode [{}]", userId, responseCode);

        String errMaintCode = mapResponseCodeToErrMaintCode(responseCode);
        if (errMaintCode == null) {
            log.warn("No matching error maintenance code for response code: {}", responseCode);
            return;
        }

        ErrorMaintenance errorMaintenance = fetchErrorMaintenance(errMaintCode, responseCode);
        SystemProvider systemProvider = systemProviderRepository.findByCode(
                RCASLoginProvider.fromName(userProfile.getProvider()).getProvider());

        String clientIp = utilityFunctions.getRemoteIpAddr(httpServletRequest);
        CfoLoginHistory cfoLoginHistory = cfoLoginHistoryMapper.mapToNewCfoLoginHistory(errorMaintenance, null,
                userProfile.getUserID(), systemProvider, auth, null, clientIp);

        publishCfoLoginHistory(cfoLoginHistory);
    }

    private String mapResponseCodeToErrMaintCode(String responseCode) {
        BizErrorCode bizErrorCode = BizErrorCode.fromValue(responseCode);
        if (bizErrorCode == null) {
            return null;
        }

        return switch (bizErrorCode) {
            case CFOAUTH1041 -> ErrMaintCode.LT07.name();
            case CFOAUTH1009 -> ErrMaintCode.LT26.name();
            default -> null;
        };
    }

    protected ApiResponse<?> maxAttemptS2uOrHardtokenOtp(String userId, String companyId, String responseCode,
            HttpServletRequest httpServletRequest) {

        // Only confirmed invalid OTPs consume an attempt.
        if (!BizErrorCode.CFOAUTH1041.getValue().equals(responseCode)) {
            ApiResponse<Object> response = new ApiResponse<>();
            response.setMsgHeader(new ErrorResponse(responseCode));
            return response;
        }
        final int MAX_ATTEMPTS = 3;

        UserAttemptCount attempt = userAttemptCountRepository
                .findByUserIdAndTypeAndUpdatedToday(userId, UserAttemptType.S2U_LOGIN_FAILED.name())
                .orElseGet(() -> initAttempt(userId));

        attempt.setCounter(attempt.getCounter() + 1);
        attempt.setUpdatedDate(OffsetDateTime.now());

        userAttemptCountRepository.save(attempt);

        int count = attempt.getCounter();
        log.info("User [{}] attempt count: {}", userId, count);

        ApiResponse<Object> response = new ApiResponse<>();

        if (count >= MAX_ATTEMPTS) {
            CommonResponse lockResponse = updateStatus(userId, companyId, 1, httpServletRequest);
            response.setMsgHeader(new ErrorResponse(
                    BizErrorCode.CFOAUTH1002.getValue().equals(lockResponse.getResponseCode())
                            ? BizErrorCode.LOCKED.getValue()
                            : lockResponse.getResponseCode()));
        } else {
            response.setMsgHeader(new ErrorResponse(responseCode));
        }

        return response;
    }

    private UserAttemptCount initAttempt(String userId) {
        UserAttemptCount attempt = new UserAttemptCount();
        attempt.setId(UUID.randomUUID().toString());
        attempt.setUserId(userId);
        attempt.setType(UserAttemptType.S2U_LOGIN_FAILED.name());
        attempt.setCounter(0);
        attempt.setCreatedDate(OffsetDateTime.now());
        attempt.setUpdatedDate(OffsetDateTime.now());
        return attempt;
    }

    protected int recordLoginFailedAttempt(String userId) {
        final String attemptType = UserAttemptType.LOGIN_FAILED.name();
        UserAttemptCount attempt = userAttemptCountRepository
                .findByUserIdAndTypeAndUpdatedToday(userId, attemptType)
                .orElseGet(() -> {
                    UserAttemptCount newAttempt = new UserAttemptCount();
                    newAttempt.setId(UUID.randomUUID().toString());
                    newAttempt.setUserId(userId);
                    newAttempt.setType(attemptType);
                    newAttempt.setCounter(0);
                    newAttempt.setCreatedDate(OffsetDateTime.now());
                    newAttempt.setUpdatedDate(OffsetDateTime.now());
                    return newAttempt;
                });

        attempt.setCounter(attempt.getCounter() + 1);
        attempt.setUpdatedDate(OffsetDateTime.now());
        userAttemptCountRepository.save(attempt);

        int count = attempt.getCounter();
        log.info("User [{}] login failed attempt count: {}", userId, count);
        return count;
    }

    protected void resetLoginFailedAttempt(String userId) {
        resetFailedAttempt(userId, UserAttemptType.LOGIN_FAILED);
        resetFailedAttempt(userId, UserAttemptType.S2U_LOGIN_FAILED);
    }

    protected void resetFailedAttempt(String userId, UserAttemptType type) {
        userAttemptCountRepository
                .findByUserIdAndTypeAndUpdatedToday(userId, type.name())
                .ifPresent(attempt -> {
                    attempt.setCounter(0);
                    attempt.setUpdatedDate(OffsetDateTime.now());
                    userAttemptCountRepository.save(attempt);
                    log.info("User [{}] {} attempt count reset to 0", userId, type);
                });
    }

    @SneakyThrows
    private CheckUserStatusRespDto checkUserStatus(VerifySimpleLoginResponse simpleLoginResponse, OffsetDateTime offset,
            LoginRequestDto loginRequest, QueryUserProfileResponse userProfile, HttpServletRequest httpServletRequest) {
        log.info("checkUserStatus executing for userId: {}", loginRequest.getUserId());

        CheckUserStatusRespDto response = new CheckUserStatusRespDto();
        String responseCode = simpleLoginResponse.getResponseCode();
        RcasLoginStatusCode userStatusCode = RcasLoginStatusCode.fromCode(responseCode);

        // Count invalid credentials locally; preserve an explicit RCAS lock response.
        if (RcasLoginStatusCode.WRONG_CREDENTIAL.getCode().equals(responseCode)
                || RcasLoginStatusCode.INVALID_PIN_CHARACTER.getCode().equals(responseCode)) {

            final int MAX_ATTEMPTS = 3;
            int count = recordLoginFailedAttempt(loginRequest.getUserId());

            if (count >= MAX_ATTEMPTS) {
                log.warn("User [{}] reached max login failed attempts ({}/{}), locking account.",
                        loginRequest.getUserId(), count, MAX_ATTEMPTS);
                CommonResponse lockResponse = updateStatus(loginRequest.getUserId(), loginRequest.getCorpId(), 1,
                        httpServletRequest);
                responseCode = BizErrorCode.CFOAUTH1002.getValue().equals(lockResponse.getResponseCode())
                        ? RcasLoginStatusCode.EXCEED_LOGIN_ATTEMPT.getCode()
                        : lockResponse.getResponseCode();
                userStatusCode = RcasLoginStatusCode.fromCode(responseCode);
            } else {
                log.info("User [{}] login failed attempt ({}/{}), returning wrong credential without locking.",
                        loginRequest.getUserId(), count, MAX_ATTEMPTS);
                userStatusCode = RcasLoginStatusCode.WRONG_CREDENTIAL;
                responseCode = RcasLoginStatusCode.WRONG_CREDENTIAL.getCode();
            }
        }

        if (userStatusCode == RcasLoginStatusCode.DEFAULT) {
            handleNullRcasLoginStatusCode(response, responseCode);
            return response;
        }

        ErrorMaintenance errorMaintenance = fetchErrorMaintenance(userStatusCode.getErrorStatusCode().name(),
                responseCode);
        CorpUser corpUser = corpUserRepository
                .findByUserIdAndIsDeletedAndIsDeactivated(loginRequest.getUserId(), false, false).orElse(null);

        // JIT Provisioning: Auto-create user if valid in RCAS but not in local DB
        if (corpUser == null && RcasLoginStatusCode.getPositiveCaseCodes().contains(responseCode)) {
            log.info("User {} not found in DB but valid in RCAS. Attempting JIT provisioning...",
                    loginRequest.getUserId());
            try {
                corpUser = jitUserProvisioningService.provisionUser(userProfile, loginRequest.getCorpId());
                log.info("JIT provisioning successful for user: {}", loginRequest.getUserId());
            } catch (Exception e) {
                log.error("JIT provisioning failed for user: {}. Falling back to redirect flow.",
                        loginRequest.getUserId(), e);
                // Fall through — corpUser remains null, handleNoCorpUser will be called below
            }
        }

        // Handle negative case codes
        if (RcasLoginStatusCode.getNegativeCaseCodes().contains(responseCode)) {
            handleNegativeCaseCodes(response, userStatusCode, simpleLoginResponse, corpUser, offset, errorMaintenance,
                    loginRequest.getUserId(), httpServletRequest);
            return response;
        }

        // check inactive user from DTBPROD
        if (corpUser != null) {
            String rcmsCorpId = (corpUser.getCorporation() != null)
                    ? corpUser.getCorporation().getCorpId()
                    : loginRequest.getCorpId();
            try {
                Optional<Boolean> isInactive = rcmsUserRepository.isUserInactive(loginRequest.getUserId(), rcmsCorpId);

                if (isInactive.isPresent() && isInactive.get()) {
                    response.setErrorCode(BizErrorCode.CFOAUTH1022.getValue());
                    return response;
                }
            } catch (Exception e) {
                log.error("Error checking inactivity status from DTBPROD: ", e);
            }
        }

        // check cooling period
        if (corpUser != null) {
            String corpId = (corpUser.getCorporation() != null)
                    ? corpUser.getCorporation().getCorpId()
                    : loginRequest.getCorpId();
            if (corpId != null && mobileService.getCoolingPeriod(loginRequest.getUserId(), corpId)) {
                response.setErrorCode(BizErrorCode.CFOAUTH1008.getValue());
                return response;
            }
        }

        List<String> roles = TokenIndicator.SOFT_TOKEN.getValue().equals(userProfile.getTokenIndi())
                ? List.of(JWTokenRole.PRE_2FA.name())
                : List.of(JWTokenRole.USER.name());

        var jwt = jwtUtil.generateAccessToken(userProfile.getUserID(), userProfile.getCompanyID(),
                userProfile.getCompanyID(), true, roles);
        long timeout = jwtUtil.returnTimeOutValue(SecurityPolicyMaint.AUTH_POLICIES_ABSOLUTE_SESSION_TIMEOUT.getCode());
        var refreshToken = jwtUtil.generateRefreshToken(userProfile.getUserID(), timeout);

        // Update history
        String clientIp = utilityFunctions.getRemoteIpAddr(httpServletRequest);
        SystemProvider systemProvider = (corpUser == null)
                ? systemProviderRepository
                        .findByCode(RCASLoginProvider.fromName(userProfile.getProvider()).getProvider())
                : corpUser.getSystemProvider();
        CfoLoginHistory cfoLoginHistory = cfoLoginHistoryMapper.mapToNewCfoLoginHistory(errorMaintenance, corpUser,
                userProfile.getUserID(), systemProvider, null, null, clientIp);

        // Handle cases for non-onboard user
        if (corpUser == null) {
            handleNoCorpUser(response, userProfile, jwt, refreshToken, simpleLoginResponse, cfoLoginHistory,
                    httpServletRequest);
            return response;
        }

        // Update user status
        resetLoginFailedAttempt(loginRequest.getUserId());
        updateUserStatus(simpleLoginResponse.getUserStatus().toString(), corpUser, offset);

        response.setErrorCode(BizErrorCode.CFOAUTH1001.getValue());
        response.setCorpUser(corpUser);
        response.setCfoLoginHistory(cfoLoginHistory);
        response.setAccessToken(jwt);
        response.setRefreshToken(refreshToken);

        // Publish login history
        // utilityFunctions.publishCfoLoginHistory(cfoLoginHistory);
        return response;
    }

    protected ErrorMaintenance fetchErrorMaintenance(String systemCode, String responseCode) {
        return errorMaintenanceRepository.findBySystemCodeAndErrorCategory(systemCode, "LOGINTYPE").orElseThrow(
                () -> new ResourceNotFoundException("Error Code not found in system due to mismatch systemCode: "
                        + systemCode + " and responseCode: " + responseCode));
    }

    protected void handleNullRcasLoginStatusCode(CheckUserStatusRespDto response, String responseCode) {
        log.error("RcasLoginStatusCode is null and responseCode from RCAS: {}", responseCode);
        // TODO: We should relies on RCAS Code and transform into RcasLoginStatusCode
        // then get the actual code and stream to front-end.
        response.setErrorCode(BizErrorCode.CFOAUTH1024.getValue());
    }

    protected void handleNegativeCaseCodes(CheckUserStatusRespDto response, RcasLoginStatusCode userStatusCode,
            VerifySimpleLoginResponse simpleLoginResponse, CorpUser corpUser,
            OffsetDateTime offset, ErrorMaintenance errorMaintenance, String userId,
            HttpServletRequest httpServletRequest) {

        log.info("handleNegativeCaseCodes is executing:::::");

        response.setErrorCode(userStatusCode.getErrorCode().getValue());
        if (corpUser != null && simpleLoginResponse != null && simpleLoginResponse.getUserStatus() != null) {
            String status = userStatusCode.getUserStatus(simpleLoginResponse.getUserStatus());
            if (status != null) {
                updateUserStatus(status, corpUser, offset);
            }
        }

        SystemProvider systemProvider = systemProviderRepository.findByCode("SYS");

        String clientIp = utilityFunctions.getRemoteIpAddr(httpServletRequest);
        response.setCfoLoginHistory(
                cfoLoginHistoryMapper.mapToNewCfoLoginHistory(errorMaintenance, corpUser, userId, systemProvider,
                        null, null, clientIp));
    }

    protected void handleNoCorpUser(CheckUserStatusRespDto response, QueryUserProfileResponse userProfile, String jwt,
            String refreshToken, VerifySimpleLoginResponse simpleLoginResponse, CfoLoginHistory cfoLoginHistory,
            HttpServletRequest httpServletRequest) {
        log.info("User not found in BBO");
        resetLoginFailedAttempt(userProfile.getUserID());

        RedirectLoginRespDto redirectLoginRespDto = redirectLoginRespMapper.mapToRedirectLoginRespDto(userProfile, jwt,
                refreshToken);

        Result<String, Exception> isPasswordExpired = handleLoginResetPassword(simpleLoginResponse, cfoLoginHistory,
                httpServletRequest);

        if (TokenIndicator.SOFT_TOKEN.getValue().equals(userProfile.getTokenIndi())) {

            S2UBaseRespDto pushResp = callS2u(jwt, userProfile.getCountryCode());
            if (pushResp != null) {
                redirectLoginRespDto.setS2u(pushResp);
            }
        }

        if (BizErrorCode.CFOAUTH1002.getValue().equals(isPasswordExpired.getData())) {
            response.setErrorCode(BizErrorCode.CFOAUTH1044.getValue());
        } else {
            response.setErrorCode(isPasswordExpired.getData());
        }

        response.setRedirectLoginRespDto(redirectLoginRespDto);

        log.info("CheckUserStatusRespDto: ", response);

        updateUserToken(jwt, refreshToken);
    }

    @Override
    public void updateUserToken(String jwt, String refreshToken) {
        log.info("updateUserToken is executing....");

        UserAndCorp userAndCorp = jwtUtil.extractUserIdAndCorpId("Bearer " + jwt);

        Optional<CorpUserToken> corpUserTokenOptional = corpUserTokenRepository
                .findByUserIdAndCorporation(userAndCorp.getUserId(), userAndCorp.getCorpId());
        CorpUserToken corpUserToken;
        if (corpUserTokenOptional.isEmpty()) {
            corpUserToken = new CorpUserToken();
            corpUserToken.setId(UUID.randomUUID().toString());
            corpUserToken.setUserId(userAndCorp.getUserId());
            corpUserToken.setCorporation(userAndCorp.getCorpId());
            corpUserToken.setDtCreated(OffsetDateTime.now());
            corpUserToken.setTsCreated(Instant.now());
        } else {
            corpUserToken = corpUserTokenOptional.get();
        }
        corpUserToken.setTokenId(jwt);
        corpUserToken.setRefreshToken(refreshToken);
        corpUserToken.setDtUpdated(OffsetDateTime.now());
        corpUserToken.setTsUpdated(Instant.now());

        transactionalService.updateToken(corpUserToken);
    }

    protected void updateUserStatus(final String userStatus, final CorpUser corpUser, OffsetDateTime offset) {
        log.info("Entering updating User Status - RCAS User Status: {}", userStatus);

        if (userStatus == null)
            return;

        Optional<UserStatusMaintenance> userStatusMaintenanceOptional = userStatusMaintenanceRepository
                .findByCode(userStatus.toUpperCase());

        if (userStatusMaintenanceOptional.isEmpty())
            return;

        try {
            log.info("Entering updating User Status - Corp User at-the-moment Code {}",
                    corpUser.getUserStatus().getCode());
            if (userStatusMaintenanceOptional.get().getCode().equalsIgnoreCase(corpUser.getUserStatus().getCode()))
                return;
        } catch (Exception ex) {
            log.error("Unable to check if Corp User Status is the same between CFO and RCAS");
        }

        log.info("Entering updating User Status - Maintenance Code {}", userStatusMaintenanceOptional.get().getCode());

        corpUser.setUpdatedDate(offset);
        corpUser.setUpdatedTimeStamp(Instant.now());
        corpUser.setUserStatus(userStatusMaintenanceOptional.get());
        transactionalService.updateCorpUser(corpUser);
    }

    @SneakyThrows
    @Override
    public ApiResponse<?> activateUser(String auth, ActivateUserReqDto activateUserRequest,
            HttpServletRequest httpServletRequest) {
        log.info("activateUser Req:>{}", utilityFunctions.convertJSONtoString(activateUserRequest));
        String userId = jwtUtil.extractUserId(auth);

        CorpUser corpUser = corpUserRepository.findByUserIdAndIsDeletedAndIsDeactivated(userId, false, false)
                .orElseThrow(
                        () -> new ResourceNotFoundException("Requested UserId Not found in system " + userId));

        ApiResponse<?> apiResponse = new ApiResponse<>();
        CommonResponse userStatusRes = updateStatus(userId, jwtUtil.extractUserIdAndCorpId(auth).getCorpId(), 0,
                httpServletRequest);
        if (userStatusRes.getResponseCode().equals("0")) {
            try {

                CommonResponse wsGenerateStaticPasswordRes = rcasService.generateStaticPwd(userId,
                        corpUser.getCorporation().getCorpId(), httpServletRequest);

                if (wsGenerateStaticPasswordRes.getResponseCode().equals(BizErrorCode.CFOAUTH1002.getValue())) {
                    apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1001.getValue()));
                } else {
                    apiResponse.setMsgHeader(new ErrorResponse(userStatusRes.getResponseCode()));
                }

            } catch (Exception e) {
                log.error("{}", e);
                apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1000.getValue()));
            }
        } else {
            if (userStatusRes.getResponseCode() != null) {
                apiResponse.setMsgHeader(new ErrorResponse(userStatusRes.getResponseCode()));
            }
        }
        log.info("activateUser Res:>{}", utilityFunctions.convertJSONtoString(apiResponse));
        return apiResponse;
    }

    @Override
    public CommonResponse updateStatus(String userId, Integer status, HttpServletRequest httpServletRequest) {
        CorpUser corpUser = corpUserRepository.findByUserIdAndIsDeletedAndIsDeactivated(userId, false, false)
                .orElseThrow(() -> new ResourceNotFoundException("Requested UserId Not found in system " + userId));
        return updateStatus(userId, corpUser.getCorporation().getCorpId(), status, httpServletRequest);
    }

    protected CommonResponse updateStatus(String userId, String companyId, Integer status,
            HttpServletRequest httpServletRequest) {
        if (companyId == null || companyId.isBlank()) {
            throw new IllegalArgumentException("Company ID is required to update user status");
        }
        CommonResponse response = rcasService.rcasUpdateStatus(userId, companyId, status, httpServletRequest);
        if (Integer.valueOf(0).equals(status)
                && BizErrorCode.CFOAUTH1002.getValue().equals(response.getResponseCode())) {
            resetLoginFailedAttempt(userId);
            resetFailedAttempt(userId, UserAttemptType.S2U_LOGIN_FAILED);
        }
        return response;
    }

    @Override
    public ApiResponse<?> logout(String auth, HttpServletRequest httpServletRequest) {
        final String LOGOUT_URL = "/login";
        RedirectResponseDto redirectResponse = new RedirectResponseDto();
        redirectResponse.setRedirectURL(LOGOUT_URL);
        log.info("logout Req:>{}", auth);

        ApiResponse<RedirectResponseDto> apiResponse = new ApiResponse<>();
        apiResponse.setMsgBody(redirectResponse);
        apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1001.getValue()));

        if (!StringUtils.hasText(auth)) {
            return apiResponse;
        }

        UserAndCorp userAndCorp = null;
        try {
            userAndCorp = jwtUtil.extractUserIdAndCorpId(auth);
        } catch (Exception e) {
            log.warn("Unable to extract user/corp from token during logout (possibly external or non-CFO token): {}",
                    e.getMessage());
        }

        if (userAndCorp == null || !StringUtils.hasText(userAndCorp.getUserId())) {
            log.info("Attempting to verify external/MATS token via MATS Verify API...");
            userAndCorp = verifyMatsToken(auth);
        }

        if (userAndCorp == null || !StringUtils.hasText(userAndCorp.getUserId())) {
            log.info("Logout processed without CFO user session cleanup");
            return apiResponse;
        }

        String userId = userAndCorp.getUserId();
        String corpId = userAndCorp.getCorpId();

        Optional<CorpUser> corpUserOpt = corpUserRepository.findByUserIdAndIsDeletedAndIsDeactivated(userId, false,
                false);
        if (!StringUtils.hasText(corpId) && corpUserOpt.isPresent() && corpUserOpt.get().getCorporation() != null) {
            corpId = corpUserOpt.get().getCorporation().getCorpId();
        }

        String token = null;
        try {
            token = jwtUtil.extractToken(auth);
        } catch (Exception e) {
            log.debug("Token extraction skipped for non-CFO token: {}", e.getMessage());
        }

        OffsetDateTime offset = OffsetDateTime.now();
        corpUserOpt.ifPresent(corpUser -> {
            corpUser.setTokenExpireDt(null);
            corpUser.setLastLogoff(offset);
            corpUserRepository.save(corpUser);
        });

        // Clean up CorpUserToken: first try by tokenId, then fallback by userId &
        // corpId, then by userId
        Optional<CorpUserToken> corpUserTokenOptional = Optional.empty();
        if (StringUtils.hasText(token)) {
            corpUserTokenOptional = corpUserTokenRepository.findByTokenId(token);
        }
        if (corpUserTokenOptional.isEmpty() && StringUtils.hasText(userId) && StringUtils.hasText(corpId)) {
            corpUserTokenOptional = corpUserTokenRepository.findByUserIdAndCorporation(userId, corpId);
        }
        if (corpUserTokenOptional.isEmpty() && StringUtils.hasText(userId)) {
            corpUserTokenOptional = corpUserTokenRepository.findByUserId(userId);
        }

        if (corpUserTokenOptional.isPresent()) {
            CorpUserToken corpUserToken = corpUserTokenOptional.get();
            corpUserToken.setTokenId(null);
            corpUserToken.setRefreshToken(null);
            corpUserToken.setDtUpdated(OffsetDateTime.now());
            corpUserToken.setTsCreated(Instant.now());

            corpUserTokenRepository.save(corpUserToken);
        }

        // Clean up CfoLoginHistory: first try by sessionId, then fallback by userId
        Optional<CfoLoginHistory> cfoLoginHistoryOptional = Optional.empty();
        if (StringUtils.hasText(token)) {
            cfoLoginHistoryOptional = cfoLoginHistoryRepository.findFirstBySessionId(token);
        }
        if (cfoLoginHistoryOptional.isEmpty() && StringUtils.hasText(userId)) {
            cfoLoginHistoryOptional = cfoLoginHistoryRepository
                    .findFirstByUserIdAndSessionIdIsNotNullOrderByLoginTimeDesc(userId);
        }
        if (cfoLoginHistoryOptional.isPresent()) {
            CfoLoginHistory loginHistory = cfoLoginHistoryOptional.get();
            loginHistory.setLogoffTime(offset);
            String clientIp = utilityFunctions.getRemoteIpAddr(httpServletRequest);
            loginHistory.setRemoteIp(clientIp);

            publishCfoLoginHistory(loginHistory);
        }

        String redisKey = redisHelper.createCacheKey(LOGIN_RSPN, userId + "_" + (corpId != null ? corpId : ""));
        redisHelper.deleteCacheByKey(redisKey);

        if (StringUtils.hasText(corpId)) {
            // Remove other bank cache
            cfoRedisCacheService.removeOtherBankFromCache(userId, corpId);

            // Remove overview cache
            cfoRedisCacheService.removeOverviewFromCache(userId, corpId);
        }

        flushUserCache(userId);

        log.info("{} successfully logout at {}", userId, offset);
        log.info("logout Res:>{}", utilityFunctions.convertJSONtoString(userId));
        return apiResponse;
    }

    private UserAndCorp verifyMatsToken(String auth) {
        try {
            if (!StringUtils.hasText(auth)) {
                return null;
            }
            String bearerToken = auth.startsWith("Bearer ") ? auth : "Bearer " + auth;
            String requestJson = "{\"appId\":\"" + (appId != null ? appId : "DEV") + "\"}";

            // Pakai JDK HttpClient: panggilan via WebClient ke MATS selalu timeout di container,
            // sedangkan JDK HttpClient dari container yang sama dijawab < 1 detik.
            log.info("Calling MATS Verify Token API at: {} (timeout {}s)", validateTokenUrl, matsVerifyTimeoutSeconds);
            java.net.http.HttpRequest httpRequest = java.net.http.HttpRequest.newBuilder(java.net.URI.create(validateTokenUrl))
                    .timeout(Duration.ofSeconds(matsVerifyTimeoutSeconds))
                    .header(HttpHeaders.AUTHORIZATION, bearerToken)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .POST(java.net.http.HttpRequest.BodyPublishers.ofString(requestJson))
                    .build();

            JsonNode response = null;
            try {
                long start = System.currentTimeMillis();
                java.net.http.HttpResponse<String> httpResponse = MATS_HTTP_CLIENT.send(httpRequest,
                        java.net.http.HttpResponse.BodyHandlers.ofString());
                log.info("MATS Verify Token HTTP {} in {}ms: {}", httpResponse.statusCode(),
                        System.currentTimeMillis() - start, httpResponse.body());
                if (httpResponse.statusCode() >= 200 && httpResponse.statusCode() < 300) {
                    response = new com.fasterxml.jackson.databind.ObjectMapper().readTree(httpResponse.body());
                }
            } catch (Exception e) {
                log.warn("MATS verify token failed: {}", e.toString());
            }

            log.info("MATS Verify Token Response: {}", response);
            if (response == null) {
                return null;
            }

            JsonNode targetNode = response;
            if (response.has("body")) {
                targetNode = response.get("body");
            } else if (response.has("data")) {
                targetNode = response.get("data");
            } else if (response.has("payload")) {
                targetNode = response.get("payload");
            }

            String userId = null;
            if (targetNode.has("userId")) {
                userId = targetNode.get("userId").asText();
            } else if (targetNode.has("user_id")) {
                userId = targetNode.get("user_id").asText();
            }

            String corpId = null;
            if (targetNode.has("companyId")) {
                corpId = targetNode.get("companyId").asText();
            } else if (targetNode.has("company_id")) {
                corpId = targetNode.get("company_id").asText();
            } else if (targetNode.has("corpId")) {
                corpId = targetNode.get("corpId").asText();
            }

            if (StringUtils.hasText(userId)) {
                return new UserAndCorp(userId, corpId != null ? corpId : "", corpId != null ? corpId : "");
            }
        } catch (Exception e) {
            log.error("Failed to verify MATS token: {}", e.getMessage(), e);
        }
        return null;
    }

    @SneakyThrows
    @Override
    public ApiResponse<?> checkForgotPasswordUser(ForgotPasswordReqDto request,
            HttpServletRequest httpServletRequest) {
        final String METHOD_NAME = "Check Forgot Password User";
        log.info("Entering {}: req={}", METHOD_NAME, utilityFunctions.convertJSONtoString(request));

        String userId = request.getUserId();
        String companyId = request.getCompanyId();
        String emailAddress = request.getEmailAddress();

        ApiResponse<FogotPasswordResDto> apiResponse = new ApiResponse<>();

        QueryUserProfileResponse userProfile = rcasService.queryUserProfile(userId, companyId, httpServletRequest);
        if (userProfile == null || RcasLoginStatusCode.USER_NOT_FOUND.getCode().equals(userProfile.getResponseCode())) {
            apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1005.getValue()));
            return apiResponse;
        }

        if (userProfile.getEmail() == null || !userProfile.getEmail().trim().equalsIgnoreCase(emailAddress.trim())) {
            log.warn("Forgot Password email mismatch. Input: {}, Registered: {}", emailAddress, userProfile.getEmail());
            apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1037.getValue()));
            return apiResponse;
        }

        FogotPasswordResDto responseDto = new FogotPasswordResDto();
        responseDto.setEmail(emailAddress);
        responseDto.setTokenIndi(userProfile.getTokenIndi());
        apiResponse.setMsgBody(responseDto);
        apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1001.getValue()));

        log.info("checkForgotPasswordUser Res:>{}", utilityFunctions.convertJSONtoString(apiResponse));
        return apiResponse;
    }

    @Override
    public ApiResponse<?> forgotPassword(ForgotPasswordReqDto forgotPasswordRequest,
            HttpServletRequest httpServletRequest) {
        final String METHOD_NAME = "Request Reset Password Email Request";
        log.info("Entering {}: req={}", METHOD_NAME, utilityFunctions.convertJSONtoString(forgotPasswordRequest));

        String userId = forgotPasswordRequest.getUserId();
        String companyId = forgotPasswordRequest.getCompanyId();
        String emailAddress = forgotPasswordRequest.getEmailAddress();

        ApiResponse<FogotPasswordResDto> apiResponse = new ApiResponse<>();

        /*
         * Optional<UserAttemptCount> userAttemptCountOptional =
         * userAttemptCountRepository
         * .findByUserIdAndTypeAndUpdatedToday(userId,
         * UserAttemptType.RESET_PASSWORD_SUCCESS.name());
         *
         * if (userAttemptCountOptional.map(uac -> Objects.equals(uac.getCounter(),
         * 1)).orElse(false)) {
         * // return Hitting Maximum Success Request Limit
         * apiResponse.setMsgHeader(new
         * ErrorResponse(BizErrorCode.CFOAUTH1036.getValue()));
         * return apiResponse;
         * }
         */

        // Validasi user profile & kesesuaian email yang terdaftar di RCAS
        QueryUserProfileResponse userProfile = rcasService.queryUserProfile(userId, companyId, httpServletRequest);
        if (userProfile == null || RcasLoginStatusCode.USER_NOT_FOUND.getCode().equals(userProfile.getResponseCode())) {
            apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1005.getValue()));
            return apiResponse;
        }

        if (userProfile.getEmail() == null || !userProfile.getEmail().trim().equalsIgnoreCase(emailAddress.trim())) {
            log.warn("Forgot Password email mismatch. Input: {}, Registered: {}", emailAddress, userProfile.getEmail());
            apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1037.getValue()));
            return apiResponse;
        }

        // Unlock user in RCAS first so that wsVerifyTokenOTP is not rejected with code
        // 21 (LOCKED)
        CommonResponse unlockResponse = updateStatus(userId, companyId, 0, httpServletRequest);
        if (!BizErrorCode.CFOAUTH1002.getValue().equals(unlockResponse.getResponseCode())) {
            apiResponse.setMsgHeader(new ErrorResponse(unlockResponse.getResponseCode()));
            return apiResponse;
        }

        if (TokenIndicator.HARD_TOKEN.getValue().equals(userProfile.getTokenIndi())
                && forgotPasswordRequest.getHardTokenOtp() != null) {
            CommonResponse validateHardTokenResponse = rcasService.rcasValidateHardToken(
                    companyId, userId, forgotPasswordRequest.getHardTokenOtp(), httpServletRequest);
            if (!BizErrorCode.CFOAUTH1002.getValue().equals(validateHardTokenResponse.getResponseCode())) {
                // If OTP validation fails, re-lock the user
                updateStatus(userId, companyId, 1, httpServletRequest);
                apiResponse.setMsgHeader(new ErrorResponse(validateHardTokenResponse.getResponseCode()));
                return apiResponse;
            }
        }

        CommonResponse wsGenerateStaticPasswordRes = rcasService.generateStaticPwd(userId, companyId,
                httpServletRequest);

        if (BizErrorCode.CFOAUTH1002.getValue().equals(wsGenerateStaticPasswordRes.getResponseCode())) {
            FogotPasswordResDto fogotPasswordResponse = new FogotPasswordResDto();
            fogotPasswordResponse.setEmail(emailAddress);
            fogotPasswordResponse.setTokenIndi(userProfile.getTokenIndi());
            apiResponse.setMsgBody(fogotPasswordResponse);

            apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1001.getValue()));
        } else {
            apiResponse.setMsgHeader(new ErrorResponse(wsGenerateStaticPasswordRes.getResponseCode()));
        }

        log.info("forgotPassword Res:>{}", utilityFunctions.convertJSONtoString(apiResponse));
        return apiResponse;
    }

    private <T> T getRandomItem(List<T> list) {
        Random random = new Random();
        int listSize = list.size();
        int randomIndex = random.nextInt(listSize);
        return list.get(randomIndex);
    }

    @Transactional
    @SneakyThrows
    @Override
    public ApiResponse<UserSecretQuestionResponseDto> userSecretQuestion(UserSecretQuestionRequestDto request,
            HttpServletRequest httpServletRequest) {

        if (request.getUserId() != null) {
            log.info("userSecretQuestion Request::::>" + request.getUserId());
        }

        ApiResponse<UserSecretQuestionResponseDto> apiResponse = new ApiResponse<>();

        // change to cross check to RCAS user, not table
        /*
         * CorpUser corpUser =
         * corpUserRepository.findByUserId(request.getUserId()).orElseThrow(
         * () -> new ResourceNotFoundException("Requested UserId Not found in system " +
         * request.getUserId())
         * );
         */
        Optional<QueryUserProfileResponse> userProfile = Optional
                .ofNullable(
                        rcasService.queryUserProfile(request.getUserId(), request.getCompanyId(), httpServletRequest));
        if (userProfile.isEmpty()) {
            apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1000.getValue()));
            return apiResponse;
        }

        if (RcasLoginStatusCode.USER_NOT_FOUND.getCode().equals(userProfile.get().getResponseCode())) {
            log.info("userProfile IS EMPTY");
            // change flow - return random from all secretQ to FEs
            UserSecretQuestionResponseDto userSecretQuestionResponseDto = new UserSecretQuestionResponseDto();

            apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1001.getValue()));
            apiResponse.setMsgBody(userSecretQuestionResponseDto);

        } else {
            log.info("userProfile :::>" + userProfile.toString());
            UserSecretQuestionResponseDto userSecretQuestionResponse = new UserSecretQuestionResponseDto();
            apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1001.getValue()));
            apiResponse.setMsgBody(userSecretQuestionResponse);
        }

        log.info("userSecretQuestion Response::::>" + request.getUserId());
        return apiResponse;
    }

    @Override
    public ApiResponse<?> maxAttemptPassword(String userId, HttpServletRequest httpServletRequest) {
        ApiResponse<?> apiResponse = new ApiResponse<>();

        UserAttemptCount userAttemptCount;
        Optional<UserAttemptCount> userAttemptCountOptional = userAttemptCountRepository
                .findByUserIdAndTypeAndUpdatedToday(userId, UserAttemptType.FORGOT_PASSWORD_FAILED.name());
        if (userAttemptCountOptional.isEmpty()) {
            userAttemptCount = new UserAttemptCount();
            userAttemptCount.setId(UUID.randomUUID().toString());
            userAttemptCount.setUserId(userId);
            userAttemptCount.setCounter(1);
            userAttemptCount.setType(UserAttemptType.FORGOT_PASSWORD_FAILED.name());
            userAttemptCount.setCreatedDate(OffsetDateTime.now());
            userAttemptCount.setUpdatedDate(OffsetDateTime.now());
        } else {
            userAttemptCount = userAttemptCountOptional.get();
            userAttemptCount.setCounter(userAttemptCountOptional.get().getCounter() + 1);
            userAttemptCount.setUpdatedDate(OffsetDateTime.now());
        }

        int attemptCount = userAttemptCount.getCounter();

        log.info("maxAttemptPassword Count:: {}", attemptCount);

        if (attemptCount < 3) {
            // return Invalid Details, where User still has chance to make mistake in giving
            // information
            apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1037.getValue()));
        }

        if (attemptCount >= 3) {
            // return Account Locked
            updateStatus(userId, 1, httpServletRequest);
            apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.LOCKED));
        }

        transactionalService.updateUserAttempt(userAttemptCount);

        return apiResponse;
    }

    @Transactional
    @Override
    public ApiResponse<RefreshTokenResp> refreshToken(String auth, RefreshTokenReq refreshTokenReq,
            HttpServletRequest httpServletRequest) {
        log.info("refreshToken calling >:::::::");

        ApiResponse<RefreshTokenResp> apiResponse = new ApiResponse<>();
        if (!StringUtils.hasText(auth)) {
            log.error("Authorization header is empty in refresh-token");
            apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1040.getValue()));
            return apiResponse;
        }

        String bearerToken = auth.startsWith("Bearer ") ? jwtUtil.extractToken(auth) : auth;

        UserAndCorp userAndCorp = null;
        boolean isCfoToken = false;
        try {
            userAndCorp = jwtUtil.returnExpiredTokenUser(bearerToken);
            if (userAndCorp != null && StringUtils.hasText(userAndCorp.getUserId())
                    && !"null".equalsIgnoreCase(userAndCorp.getUserId())) {
                isCfoToken = true;
            }
        } catch (Exception e) {
            log.info("Token in auth header is not a valid CFO token (possibly MATS/external token): {}",
                    e.getMessage());
        }

        if (!isCfoToken) {
            log.info("Attempting to verify external/MATS token via MATS Verify API for refresh-token...");
            userAndCorp = verifyMatsToken(auth);
        }

        if (userAndCorp == null || !StringUtils.hasText(userAndCorp.getUserId())
                || "null".equalsIgnoreCase(userAndCorp.getUserId())) {
            log.error("Failed to extract user from token (neither CFO nor MATS token is valid)");
            apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1040.getValue()));
            return apiResponse;
        }

        String userId = userAndCorp.getUserId();
        String corpId = userAndCorp.getCorpId();
        if (StringUtils.hasText(refreshTokenReq.getCurrCorpId())) {
            corpId = refreshTokenReq.getCurrCorpId();
        }
        String mainCorpId = userAndCorp.getMainCorpId();

        CorpUser corpUser = corpUserRepository
                .findByUserIdAndIsDeletedAndIsDeactivated(userId, false, false).orElse(null);

        if (corpUser != null) {
            if ((!StringUtils.hasText(corpId) || "null".equalsIgnoreCase(corpId))
                    && corpUser.getCorporation() != null) {
                corpId = corpUser.getCorporation().getCorpId();
            }
            if ((!StringUtils.hasText(mainCorpId) || "null".equalsIgnoreCase(mainCorpId))
                    && corpUser.getCorporation() != null) {
                mainCorpId = corpUser.getCorporation().getCorpId();
            }

            OffsetDateTime offset = OffsetDateTime.now();

            if (isCfoToken) {
                if (corpUser.getTokenExpireDt() != null) {
                    if (corpUser.getTokenExpireDt().compareTo(offset) < 0) {
                        corpUser.setTokenExpireDt(null);
                        apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1010.getValue()));
                        return apiResponse;
                    }
                } else {
                    apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1003.getValue()));
                    return apiResponse;
                }
            }

            corpUser.setTokenExpireDt(offset.plus(jwtUtil.getRefreshExpirationTime(), ChronoUnit.MILLIS));
            corpUser.setUpdatedDate(offset);
            corpUser.setUpdatedTimeStamp(Instant.now());
            corpUserRepository.save(corpUser);
        } else {
            log.error("CorpUser not found or deactivated for userId: {}", userId);
            apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1018.getValue()));
            return apiResponse;
        }

        List<String> roles = List.of(JWTokenRole.USER.name());
        String jwt;
        String refreshToken = refreshTokenReq.getRefreshToken();

        if (isCfoToken) {
            boolean isExpired = true;
            try {
                isExpired = jwtUtil.isTokenExpired(refreshToken);
            } catch (Exception e) {
                log.warn("Invalid refresh token format: {}", e.getMessage());
                isExpired = true;
            }

            if (isExpired) {
                log.error("{}: {}", BizErrorCode.CFOAUTH1040.getValue(), BizErrorCode.CFOAUTH1040.getDescription());
                apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1040.getValue()));
                return apiResponse;
            }

            try {
                List<String> extractedRoles = jwtUtil.returnExpiredTokenUserRole(bearerToken);
                if (extractedRoles != null && !extractedRoles.isEmpty()) {
                    roles = extractedRoles;
                }
            } catch (Exception e) {
                log.debug("Roles extraction from token skipped: {}", e.getMessage());
            }

            Optional<CorpUserToken> corpUserTokenOpt = corpUserTokenRepository
                    .findByRefreshToken(refreshToken);
            if (corpUserTokenOpt.isEmpty() && StringUtils.hasText(corpId)) {
                corpUserTokenOpt = corpUserTokenRepository.findByUserIdAndCorporation(userId, corpId);
            }
            if (corpUserTokenOpt.isEmpty()) {
                corpUserTokenOpt = corpUserTokenRepository.findByUserId(userId);
            }

            CorpUserToken corpUserToken = corpUserTokenOpt.orElseThrow(
                    () -> new ResourceNotFoundException(
                            "Requested Refresh Token Not found in Corp User Token: " + userId));

            jwt = jwtUtil.renewToken(userId, corpId, mainCorpId, refreshToken, roles);

            corpUserToken.setTokenId(jwt);
            corpUserToken.setDtUpdated(OffsetDateTime.now());
            corpUserToken.setTsUpdated(Instant.now());
            corpUserTokenRepository.save(corpUserToken);

            CfoLoginHistory cfoLoginHistory = cfoLoginHistoryRepository
                    .findFirstByRefreshToken(refreshToken).orElse(null);
            if (cfoLoginHistory != null) {
                cfoLoginHistory.setSessionId(jwt);
                publishCfoLoginHistory(cfoLoginHistory);
            }
        } else {
            // MATS / Hybrid mode:
            // Client authenticated with a valid MATS token.
            // Generate a valid CFO token (HS256) so subsequent calls to CFO microservices
            // via Gateway succeed.
            refreshToken = jwtUtil.generateRefreshToken(userId, jwtUtil.getRefreshExpirationTime());
            jwt = jwtUtil.generateAccessToken(userId, corpId, mainCorpId != null ? mainCorpId : corpId, true, roles);

            Optional<CorpUserToken> corpUserTokenOpt = Optional.empty();
            if (StringUtils.hasText(corpId)) {
                corpUserTokenOpt = corpUserTokenRepository.findByUserIdAndCorporation(userId, corpId);
            }
            if (corpUserTokenOpt.isEmpty()) {
                corpUserTokenOpt = corpUserTokenRepository.findByUserId(userId);
            }

            CorpUserToken corpUserToken;
            if (corpUserTokenOpt.isPresent()) {
                corpUserToken = corpUserTokenOpt.get();
            } else {
                corpUserToken = new CorpUserToken();
                corpUserToken.setId(UUID.randomUUID().toString());
                corpUserToken.setUserId(userId);
                corpUserToken.setCorporation(corpId);
                corpUserToken.setDtCreated(OffsetDateTime.now());
                corpUserToken.setTsCreated(Instant.now());
            }

            corpUserToken.setTokenId(jwt);
            corpUserToken.setRefreshToken(refreshToken);
            corpUserToken.setDtUpdated(OffsetDateTime.now());
            corpUserToken.setTsUpdated(Instant.now());
            corpUserTokenRepository.save(corpUserToken);
        }

        apiResponse.setMsgBody(new RefreshTokenResp(jwt, refreshToken));
        apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1001.getValue()));

        return apiResponse;
    }

    @Transactional
    @SneakyThrows
    @Override
    public ApiResponse<RegenerateTokenResp> regenerateAccessToken(String token, RegenerateTokenReq request,
            HttpServletRequest httpServletRequest) {
        log.info("generateAccessToken trigger::::: {}", request.getCorpId());

        ApiResponse<RegenerateTokenResp> apiResponse = new ApiResponse<>();
        UserAndCorp userAndCorp = jwtUtil.extractUserIdAndCorpId(token);
        String newAccessToken = jwtUtil.renewToken(userAndCorp.getUserId(), request.getCorpId(),
                userAndCorp.getMainCorpId(), request.getRefreshToken(), List.of(JWTokenRole.USER.name()));

        String pureToken = jwtUtil.extractToken(token);

        String deviceTokenCookie = null;

        CorpUser corpUser = corpUserRepository.findByUserId(userAndCorp.getUserId()).orElseThrow(
                () -> new ResourceNotFoundException("Requested UserId Not found in system " + userAndCorp.getUserId()));
        Corp corp = Optional.ofNullable(corpRepository.findByCorpId(request.getCorpId())).orElseThrow(
                () -> new ResourceNotFoundException("Requested Corp Id Not found in system " + request.getCorpId()));
        QueryUserProfileResponse userProfile = rcasService.queryUserProfile(userAndCorp.getUserId(),
                userAndCorp.getCorpId(), httpServletRequest);

        try {
            // CfoLoginHistory cfoLoginHistory =
            // cfoLoginHistoryRepository.findFirstBySessionId(pureToken).orElseThrow(
            // () -> new ResourceNotFoundException("Requested Token Not found in CFO Login
            // History " + userAndCorp.getUserId())
            // );

            CfoLoginHistory cfoLoginHistory = cfoLoginHistoryRepository.findFirstBySessionId(pureToken).orElse(null);

            CorpUserToken corpUserToken = corpUserTokenRepository.findByTokenId(pureToken).orElseThrow(
                    () -> new ResourceNotFoundException("Requested Token Not found in system " + token));

            String refreshToken = corpUserToken.getRefreshToken();

            corpUserToken.setTokenId(null);
            corpUserToken.setRefreshToken(null);
            corpUserTokenRepository.save(corpUserToken);

            CorpUserToken switchCompanyCorpUserToken;
            Optional<CorpUserToken> switchCompanyCorpUserTokenOptional = corpUserTokenRepository
                    .findByUserIdAndCorporation(userAndCorp.getUserId(), request.getCorpId());
            if (switchCompanyCorpUserTokenOptional.isEmpty()) {
                switchCompanyCorpUserToken = new CorpUserToken();
                switchCompanyCorpUserToken.setId(UUID.randomUUID().toString());
                switchCompanyCorpUserToken.setUserId(userAndCorp.getUserId());
                switchCompanyCorpUserToken.setCorporation(request.getCorpId());
                switchCompanyCorpUserToken.setDtCreated(OffsetDateTime.now());
                switchCompanyCorpUserToken.setTsCreated(Instant.now());
            } else {
                switchCompanyCorpUserToken = switchCompanyCorpUserTokenOptional.get();
            }
            switchCompanyCorpUserToken.setTokenId(newAccessToken);
            switchCompanyCorpUserToken.setRefreshToken(refreshToken);
            switchCompanyCorpUserToken.setDtUpdated(OffsetDateTime.now());
            switchCompanyCorpUserToken.setTsUpdated(Instant.now());

            corpUserTokenRepository.save(switchCompanyCorpUserToken);

            ErrorMaintenance switchCompany = errorMaintenanceRepository
                    .findBySystemCodeAndErrorCategory(ErrMaintCode.LT33.name(), "LOGINTYPE").orElseThrow(
                            () -> new ResourceNotFoundException(
                                    "Requested Error Code not found in system: " + ErrMaintCode.LT33.name()));

            if (cfoLoginHistory != null) {
                String clientIp = utilityFunctions.getRemoteIpAddr(httpServletRequest);
                cfoLoginHistory.setRemoteIp(clientIp);
                cfoLoginHistory.setLogoffTime(OffsetDateTime.now());

                publishCfoLoginHistory(cfoLoginHistory);

                CfoLoginHistory loginHistory = cfoLoginHistoryMapper.mapToCfoLoginHistory(
                        cfoLoginHistory,
                        newAccessToken,
                        corp,
                        switchCompany);

                publishCfoLoginHistory(loginHistory);
            }

            log.info("Entering code block of Regenerate Access Code capturing User Info and Corp");
            LoginResponseDto loginResponse = constructLoginResponseDto(corpUser, pureToken, refreshToken, userProfile,
                    null,
                    corp.getCorpId(), corp.getCorpLongName(), false);

            String redisKey = redisHelper.createCacheKey(LOGIN_RSPN, corpUser.getUserId() + "_" + corp.getCorpId());
            redisHelper.deleteCacheByKey(redisKey);
            redisHelper.save(redisKey, loginResponse);

            String tokenForEntitlement = jwtUtil.BEARER + newAccessToken;

            // Save new product, acct product entitlement to cache
            accountProductEntitlementService
                    .saveEntitlementToCache(jwtUtil.extractUserIdAndCorpId(tokenForEntitlement));

        } catch (Exception ex) {
            log.error(ex.getMessage());
        } finally {
            log.info("Exiting code block of Regenerate Access Code capturing User Info and Corp");
            RegenerateTokenResp response = RegenerateTokenResp.builder()
                    .accessToken(newAccessToken)
                    .deviceTokenCookie(deviceTokenCookie)
                    .build();
            apiResponse.setMsgBody(response);
            apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1001.getValue()));
        }

        return apiResponse;
    }

    @Transactional
    @Override
    public ApiResponse<GenerateMobileTokenResp> generateMobileToken(GenerateMobileTokenReq request) {
        log.info("generateMobileToken is executing....: {}, {}", request.getMobileUserId(), request.getMobileCorpId());

        ApiResponse<GenerateMobileTokenResp> apiResponse = new ApiResponse<>();

        String mobileToken = jwtUtil.generateAccessToken(request.getMobileUserId(), request.getMobileCorpId(),
                request.getMobileMainCorpId(), false, List.of(JWTokenRole.USER.name()));

        Optional<CorpUserToken> corpUserTokenMobileOptional = corpUserTokenRepository
                .findByUserIdAndCorporation(request.getMobileUserId(), request.getMobileCorpId());
        CorpUserToken corpUserTokenMobile;
        if (corpUserTokenMobileOptional.isEmpty()) {
            corpUserTokenMobile = new CorpUserToken();
            corpUserTokenMobile.setId(UUID.randomUUID().toString());
            corpUserTokenMobile.setUserId(request.getMobileUserId());
            corpUserTokenMobile.setCorporation(request.getMobileCorpId());
            corpUserTokenMobile.setDtCreated(OffsetDateTime.now());
            corpUserTokenMobile.setTsCreated(Instant.now());
        } else {
            corpUserTokenMobile = corpUserTokenMobileOptional.get();
        }
        corpUserTokenMobile.setMobileTokenId(mobileToken);
        corpUserTokenMobile.setDtUpdated(OffsetDateTime.now());
        corpUserTokenMobile.setTsUpdated(Instant.now());

        corpUserTokenRepository.save(corpUserTokenMobile);

        apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1001.getValue()));
        apiResponse.setMsgBody(new GenerateMobileTokenResp(mobileToken));

        return apiResponse;
    }

    // private void prepareAndSendNotification (String userId, String serviceName,
    // String jwtToken){
    // try {
    // NotificationProcessingRequest notificationProcessingRequest = new
    // NotificationProcessingRequest();
    // notificationProcessingRequest.setMakerUserId(null);
    // notificationProcessingRequest.setOwnerId(userId);
    // notificationProcessingRequest.setEventAction(AdminEventEnum.USER_INIT_APPR);
    // Map<String, String> data = new HashMap<>();
    // data.put("serviceName", serviceName);
    // data.put("transactionRef", UtilityFunctions.maskTransactionRef(userId));
    // notificationProcessingRequest.setData(data);
    //
    // ApiRequestDTO<NotificationProcessingRequest> requestDTO = new
    // ApiRequestDTO<>();
    // requestDTO.setBaseUrl(notificationUrl);
    // requestDTO.setUri(notificationUri);
    // requestDTO.setBody(notificationProcessingRequest);
    // requestDTO.setAuthToken(jwtToken);
    // requestDTO.setHttpMethod(POST);
    // requestDTO.setResponseType(new ParameterizedTypeReference<>() {});
    // webclient.callHost(requestDTO);
    // }
    // catch (Exception exception) {
    // log.error("Error sending notification:", exception);
    // }
    // }

    @SneakyThrows
    @Transactional
    @Override
    public ApiResponse<?> loginWithSecretQuestion(String jwtToken, SecretQuestionDto secretQuestion,
            HttpServletRequest httpServletRequest) {
        log.info("loginWithSecretQuestion Req:>{}", utilityFunctions.convertJSONtoString(secretQuestion));

        UserAndCorp userAndCorp = jwtUtil.extractUserIdAndCorpId(jwtToken);
        String userId = userAndCorp.getUserId();

        QueryUserProfileResponse userProfile = rcasService.queryUserProfile(userId, userAndCorp.getCorpId(),
                httpServletRequest);
        // User ID and password are verified here

        if (userProfile == null) {
            // No access and refresh token is returned
            log.error("Error code {}: {}", BizErrorCode.CFOAUTH1028.getValue(),
                    BizErrorCode.CFOAUTH1028.getDescription());
            return new ApiResponse<LoginResponseDto>(new ErrorResponse(BizErrorCode.CFOAUTH1028.getValue()), null);
        }

        // Checking did in /login endpoint
        CorpUser corpUser = corpUserRepository.findByUserId(userId).orElseThrow(
                () -> new ResourceNotFoundException("Requested UserId Not found in system " + userId));

        // SEMENTARA: perusahaan diambil dari RCAS (sama dengan corpId di JWT),
        // jika tidak ada di TBL_CORP pakai perusahaan dari TBL_CORP_USR.
        String dbCorpId = corpUser.getCorporation().getCorpId();
        String loginCorpId = (userProfile.getCompanyID() != null && !userProfile.getCompanyID().isBlank())
                ? userProfile.getCompanyID()
                : dbCorpId;
        Corp corp = Optional.ofNullable(corpRepository.findByCorpId(loginCorpId))
                .or(() -> Optional.ofNullable(corpRepository.findByCorpId(dbCorpId)))
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Requested Corp Id Not found in system " + loginCorpId));
        log.info("loginWithSecretQuestion company: userId={}, loginCorpId={}, responseCorpId={}",
                userId, loginCorpId, corp.getCorpId());

        long timeout = jwtUtil.returnTimeOutValue(SecurityPolicyMaint.AUTH_POLICIES_ABSOLUTE_SESSION_TIMEOUT.getCode());

        // Here onwards, access token and refresh token will be returned
        List<String> roles = TokenIndicator.SOFT_TOKEN.getValue().equals(userProfile.getTokenIndi())
                ? List.of(JWTokenRole.PRE_2FA.name())
                : List.of(JWTokenRole.USER.name());

        String accessToken = jwtUtil.generateAccessToken(userProfile.getUserID(), userProfile.getCompanyID(),
                userProfile.getCompanyID(), true, roles);
        String refreshToken = jwtUtil.generateRefreshToken(userProfile.getUserID(), timeout);
        updateUserToken(accessToken, refreshToken);

        CheckUserStatusRespDto userStatus = new CheckUserStatusRespDto();
        userStatus.setAccessToken(accessToken);
        userStatus.setRefreshToken(refreshToken);

        ApiResponse<LoginResponseDto> apiResponse = new ApiResponse<>();

        LoginResponseDto loginResponse = constructLoginResponseDto(
                corpUser,
                userStatus.getAccessToken(),
                userStatus.getRefreshToken(),
                userProfile,
                null,
                corp.getCorpId(),
                corp.getCorpLongName(),
                true);
        apiResponse.setMsgBody(loginResponse);
        apiResponse.setMsgHeader(new ErrorResponse("0"));
        flushUserCache(corpUser.getUserId());
        String tokenForEntitlement = jwtUtil.BEARER + accessToken;
        accountProductEntitlementService.saveEntitlementToCache(jwtUtil.extractUserIdAndCorpId(tokenForEntitlement));

        log.info("loginWithSecretQuestion Res:>{}", utilityFunctions.convertJSONtoString(apiResponse));
        return apiResponse;
    }

    @Override
    public ApiResponse<Void> updateResetPasswordDate(UserIdRequest request) {
        CorpUser corpUser = corpUserRepository
                .findByUserIdAndIsDeletedAndIsDeactivated(request.getUserId(), false, false).orElse(null);

        if (corpUser == null) {
            return new ApiResponse<>(new ErrorResponse(BizErrorCode.CFOAUTH1005.getValue()), null);
        }

        logPasswordResetAttempt(corpUser.getUserId(), UserAttemptType.RESET_PASSWORD_SUCCESS.name());

        return new ApiResponse<>(new ErrorResponse(BizErrorCode.CFOAUTH1001.getValue()), null);
    }

    @Override
    public ApiResponse<?> externalConstructLoginResponse(String auth, HttpServletRequest httpServletRequest) {

        UserAndCorp userAndCorp = jwtUtil.extractUserIdAndCorpId(auth);

        CorpUser corpUser = getCorpUser(userAndCorp);
        CorpUserToken refreshToken = getRefreshToken(jwtUtil.extractToken(auth));
        QueryUserProfileResponse queryUserProfileResponse = getRcasUserProfile(userAndCorp, httpServletRequest);

        LoginResponseDto loginResponseDto = constructLoginResponseDto(corpUser, auth, refreshToken.getRefreshToken(),
                queryUserProfileResponse, null, userAndCorp.getUserId(), userAndCorp.getCorpId(), false);

        return new ApiResponse<>(new ErrorResponse(BizErrorCode.CFOAUTH1001.getValue()), loginResponseDto);
    }

    private CorpUser getCorpUser(UserAndCorp userAndCorp) {
        return corpUserRepository.findByUserId(userAndCorp.getUserId()).orElseThrow(
                () -> new ResourceNotFoundException("Requested UserId Not found in system " + userAndCorp.getUserId()));
    }

    private CorpUserToken getRefreshToken(String jwt) {
        return corpUserTokenRepository.findByTokenId(jwt).orElseThrow(
                () -> new ResourceNotFoundException("Requested jwt token Not found in system " + jwt));
    }

    private QueryUserProfileResponse getRcasUserProfile(UserAndCorp userAndCorp,
            HttpServletRequest httpServletRequest) {
        return rcasService.queryUserProfile(userAndCorp.getUserId(), userAndCorp.getCorpId(), httpServletRequest);
    }
}
