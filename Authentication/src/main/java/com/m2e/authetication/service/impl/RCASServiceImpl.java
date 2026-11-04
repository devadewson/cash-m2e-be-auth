package com.m2e.authetication.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.m2e.authetication.consts.BizErrorCode;
import com.m2e.authetication.consts.ErrMaintCode;
import com.m2e.authetication.dto.changepassword.ChangePasswordRequest;
import com.m2e.authetication.dto.changepassword.ForceChangeStaticPwdReqDto;
import com.m2e.authetication.dto.common.CommonResponse;
import com.m2e.authetication.dto.hardtokenotp.RcasVerifyTokenOtpReqDto;
import com.m2e.authetication.dto.login.LoginRequestDto;
import com.m2e.authetication.dto.login.QueryUserProfileResponse;
import com.m2e.authetication.dto.login.VerifySimpleLoginResponse;
import com.m2e.authetication.dto.verifyserial.ValidateHardtokenSerialReqDto;
import com.m2e.authetication.exception.ResourceNotFoundException;
import com.m2e.authetication.mapper.CfoLoginHistoryMapper;
import com.m2e.authetication.repository.CorpUserRepository;
import com.m2e.authetication.repository.ErrorMaintenanceRepository;
import com.m2e.authetication.repository.SystemProviderRepository;
import com.m2e.authetication.service.ApiClientCallService;
import com.m2e.authetication.service.RCASService;
import com.m2e.authetication.util.UtilityFunctions;
import com.m2e.model.sso.audit.SystemProvider;
import com.m2e.model.sso.base.CfoLoginHistory;
import com.m2e.model.sso.base.CorpUser;
import com.m2e.model.sso.base.ErrorMaintenance;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@ConditionalOnProperty(name = "m2e.implementation", havingValue = "production", matchIfMissing = true)
@Service
@Slf4j
public class RCASServiceImpl implements RCASService {

    @Autowired
    CorpUserRepository corpUserRepository;

    @Value("${rcas.wsQueryUserProfile.url}")
    protected String queryUserProfile;

    @Value("${rcas.wsVerifySimpleLogin.url}")
    protected String wsVerifySimpleLoginUrl;

    @Value("${rcas.wsForceChangeStaticPassword.url}")
    protected String wsForceChangeStaticPasswordUrl;

    @Value("${rcas.wsValidateTokenSerialNo.url}")
    protected String wsValidateTokenSerialNoUrl;

    @Value("${rcas.wsVerifyTokenOTP.url}")
    protected String wsVerifyTokenOTPUrl;

    @Value("${rcas.wsUpdateUserStatus.url}")
    protected String wsUpdateUserStatusUrl;

    @Value("${rcas.wsGenerateStaticPassword.url}")
    protected String wsGenerateStaticPasswordUrl;

    @Autowired
    UtilityFunctions utilityFunctions;

    @Autowired
    CfoLoginHistoryMapper cfoLoginHistoryMapper;

    @Autowired
    ApiClientCallService apiClientCallService;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    SystemProviderRepository systemProviderRepository;

    @Autowired
    ErrorMaintenanceRepository errorMaintenanceRepository;

    protected static final String LOG_PREFIX = "[RCASService]";

    protected static final Marker RCAS_MARKER = MarkerFactory.getMarker("RCAS_SERVICE");

    @Override
    public QueryUserProfileResponse queryUserProfile(String userId, HttpServletRequest request) {
        return queryUserProfile(userId, null, request);
    }

    @Override
    public QueryUserProfileResponse queryUserProfile(String userId, String companyId, HttpServletRequest request) {
        log.info(RCAS_MARKER, "{} [queryUserProfile] [START] [userId={}, companyId={}]", LOG_PREFIX, userId, companyId);

        if (companyId == null) {
            companyId = corpUserRepository.findByUserIdAndIsDeletedAndIsDeactivated(userId, false, false)
                    .map(corpUser -> corpUser.getCorporation() != null ? corpUser.getCorporation().getCorpId() : null)
                    .orElse(null);
        }

        JSONObject requestBody = new JSONObject()
                .put("userId", userId)
                .put("companyId", companyId != null ? companyId : "");

        return callRCASService(queryUserProfile, requestBody.toString(), request, QueryUserProfileResponse.class)
                .block();
    }

    @Override
    public VerifySimpleLoginResponse rcasVerifySimpleLogin(LoginRequestDto loginRequest,
            QueryUserProfileResponse userProfile, HttpServletRequest request) {
        log.info(RCAS_MARKER, "{} [rcasVerifySimpleLogin] [START] [Request: userId={}]", LOG_PREFIX,
                loginRequest.getUserId());

        JSONObject requestBody = new JSONObject()
                .put("userId", loginRequest.getUserId())
                .put("password", loginRequest.getPassword())
                .put("pinLength", loginRequest.getPinLength())
                .put("nonce", loginRequest.getNonce())
                .put("companyId", loginRequest.getCorpId());

        return callRCASService(wsVerifySimpleLoginUrl, requestBody.toString(), request, VerifySimpleLoginResponse.class)
                .block();
    }

    @Override
    public CommonResponse changeStaticPassword(String userId, String companyId, ChangePasswordRequest changePasswordRequest,
            HttpServletRequest request) {
        log.info(RCAS_MARKER, "{} [changeStaticPassword] [START] [Request: userId={}, companyId={}]", LOG_PREFIX, userId, companyId);

        ForceChangeStaticPwdReqDto rcasRequest = new ForceChangeStaticPwdReqDto();
        rcasRequest.setCompanyId(companyId);
        rcasRequest.setUserId(userId);
        rcasRequest.setNewPassword(changePasswordRequest.getNewPassword());
        rcasRequest.setOldPassword(changePasswordRequest.getOldPassword());
        rcasRequest.setNonce(changePasswordRequest.getNonce());
        rcasRequest.setOldPinLength(changePasswordRequest.getOldLen());
        rcasRequest.setNewPinLength(changePasswordRequest.getNewLen());

        return callRCASService(wsForceChangeStaticPasswordUrl, rcasRequest, request, CommonResponse.class).block();
    }

    @Override
    public CommonResponse changeStaticPassword(String userId, ChangePasswordRequest changePasswordRequest,
            CorpUser corpUser, HttpServletRequest request) {
        String companyId = (corpUser != null && corpUser.getCorporation() != null)
                ? corpUser.getCorporation().getCorpId()
                : null;
        return changeStaticPassword(userId, companyId, changePasswordRequest, request);
    }

    @Override
    public CommonResponse rcasValidateHardToken(String companyId, String userId, String token,
            HttpServletRequest request) {
        log.info(RCAS_MARKER, "{} [rcasValidateHardToken] [START] [Request: userId={}, companyId={}]", LOG_PREFIX,
                userId, companyId);

        RcasVerifyTokenOtpReqDto rcasVerifyTokenOtpReqDto = new RcasVerifyTokenOtpReqDto();
        rcasVerifyTokenOtpReqDto.setUserId(userId);
        rcasVerifyTokenOtpReqDto.setCompanyId(companyId);
        rcasVerifyTokenOtpReqDto.setTokenOTP(token);

        return callRCASService(wsVerifyTokenOTPUrl, rcasVerifyTokenOtpReqDto, request, CommonResponse.class).block();
    }

    @Override
    public CommonResponse generateStaticPwd(String userId, String companyId, HttpServletRequest request) {
        log.info(RCAS_MARKER, "[Method: generateStaticPwd] [Start] [Request: userId={}, companyId={}]", userId,
                companyId);

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("userId", userId);
        jsonObject.put("companyId", companyId);

        return callRCASService(wsGenerateStaticPasswordUrl, jsonObject.toString(), request, CommonResponse.class)
                .block();
    }

    @Override
    public CommonResponse validateHardTokenSerial(String userId, ValidateHardtokenSerialReqDto validateSerialnoRequest,
            HttpServletRequest request) {
        log.info(RCAS_MARKER, "{} [validateHardTokenSerial] [START] [Request: userId={}]", LOG_PREFIX, userId);

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("userId", userId);
        jsonObject.put("companyId", validateSerialnoRequest.getCompanyId());
        jsonObject.put("tokenSerialNo", validateSerialnoRequest.getTokenSerialNo());

        return callRCASService(wsValidateTokenSerialNoUrl, jsonObject.toString(), request, CommonResponse.class)
                .block();
    }

    @Override
    public CommonResponse rcasUpdateStatus(String userId, String companyId, Integer status,
            HttpServletRequest request) {
        log.info(RCAS_MARKER, "{} [rcasUpdateStatus] [START] [Request: userId={}, status={}]", LOG_PREFIX, userId,
                status);

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("companyId", companyId);
        jsonObject.put("userId", userId);
        jsonObject.put("userStatus", status);
        jsonObject.put("userStatusDesc", "Convergence Status");

        return callRCASService(wsUpdateUserStatusUrl, jsonObject.toString(), request, CommonResponse.class).block();
    }

    protected <T, R> Mono<R> callRCASService(String url, T requestBody, HttpServletRequest httpRequest,
            Class<R> responseType) {
        log.info(RCAS_MARKER, "{} [callRCASService] [START] [URL: {}] [RequestBody: {}]", LOG_PREFIX, url, requestBody);

        HttpHeaders headers = utilityFunctions.getHeaders();
        long startTime = System.currentTimeMillis();

        return apiClientCallService.sendPostRequest(url, requestBody, headers, responseType)
                .doOnSuccess(
                        res -> log.info(RCAS_MARKER, "{} [callRCASService] [SUCCESS] [Response: {}]", LOG_PREFIX, res))
                .doOnTerminate(() -> log.info(RCAS_MARKER, "{} [callRCASService] [END] [Duration: {} ms]", LOG_PREFIX,
                        (System.currentTimeMillis() - startTime)))
                .onErrorResume(WebClientResponseException.class,
                        e -> handleRCASFailure(e, requestBody, httpRequest, responseType));
    }

    private <R> Mono<R> handleRCASFailure(WebClientResponseException e, Object requestBody, HttpServletRequest request,
            Class<R> responseType) {
        log.error(RCAS_MARKER, "{} [handleRCASFailure] [ERROR] [Status={} Message={}] [RequestBody: {}]", LOG_PREFIX,
                e.getStatusCode(), e.getMessage(), requestBody);

        if (e.getStatusCode().is5xxServerError()) {
            String userId = extractUserId(requestBody);
            handleServerError(request, userId);
            return Mono.just(getDefaultResponse(responseType));
        }
        return Mono.error(e);
    }

    private void handleServerError(HttpServletRequest request, String userId) {
        log.error(RCAS_MARKER, "{} [handleServerError] [START] [userId={}]", LOG_PREFIX, userId);

        ErrorMaintenance errorMaintenance = getErrorMaintenance(ErrMaintCode.LT31.name(),
                BizErrorCode.CFOAUTH1000.getValue());
        SystemProvider systemProvider = systemProviderRepository.findByCode("SYS");
        String clientIp = utilityFunctions.getRemoteIpAddr(request);

        CfoLoginHistory cfoLoginHistory = cfoLoginHistoryMapper.mapToNewCfoLoginHistory(
                errorMaintenance, null, userId, systemProvider, null, null, clientIp);

        log.info("MQ disabled; skipping RCAS login history publish for userId={}", userId);
    }

    private ErrorMaintenance getErrorMaintenance(String systemCode, String responseCode) {
        log.info(RCAS_MARKER, "{} [getErrorMaintenance] [START] [systemCode={}, responseCode={}]", LOG_PREFIX,
                systemCode, responseCode);

        return errorMaintenanceRepository.findBySystemCodeAndErrorCategory(systemCode, "LOGINTYPE").orElseThrow(
                () -> new ResourceNotFoundException(
                        "Error Code not found: systemCode=" + systemCode + " responseCode=" + responseCode));
    }

    private <R> R getDefaultResponse(Class<R> responseType) {
        log.info(RCAS_MARKER, "{} [getDefaultResponse] [START] [responseType={}]", LOG_PREFIX,
                responseType.getSimpleName());

        if (responseType.equals(QueryUserProfileResponse.class)) {
            return responseType.cast(QueryUserProfileResponse.DEFAULT_INSTANCE);
        } else if (responseType.equals(VerifySimpleLoginResponse.class)) {
            return responseType.cast(VerifySimpleLoginResponse.DEFAULT_INSTANCE);
        } else if (responseType.equals(CommonResponse.class)) {
            return responseType.cast(CommonResponse.DEFAULT_INSTANCE);
        }
        return null;
    }

    private String extractUserId(Object requestBody) {
        log.info(RCAS_MARKER, "{} [extractUserId] [START] [RequestBody: {}]", LOG_PREFIX, requestBody);

        if (requestBody == null) {
            return StringUtils.EMPTY;
        }

        try {
            if (requestBody instanceof JSONObject) {
                // If it's a JSONObject
                JSONObject jsonObject = (JSONObject) requestBody;
                return jsonObject.optString("userId", StringUtils.EMPTY);
            } else {
                // If it's a Java object (POJO)
                JsonNode jsonNode = objectMapper.valueToTree(requestBody);
                return jsonNode.path("userId").asText(StringUtils.EMPTY);
            }
        } catch (Exception e) {
            log.error(RCAS_MARKER, "{} [extractUserId] [ERROR] [Failed to extract userId: {}]", LOG_PREFIX,
                    e.getMessage(), e);
            return StringUtils.EMPTY;
        }
    }
}
