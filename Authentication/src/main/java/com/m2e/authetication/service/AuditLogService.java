package com.m2e.authetication.service;

import com.m2e.authetication.consts.BizErrorCode;
import com.m2e.authetication.consts.ErrMaintCode;
import com.m2e.authetication.consts.RCASLoginProvider;
import com.m2e.authetication.dto.common.ApiResponse;
import com.m2e.authetication.dto.common.ErrorResponse;
import com.m2e.authetication.dto.login.QueryUserProfileResponse;
import com.m2e.authetication.exception.ResourceNotFoundException;
import com.m2e.authetication.mapper.CfoLoginHistoryMapper;
import com.m2e.authetication.repository.CorpUserRepository;
import com.m2e.authetication.repository.ErrorMaintenanceRepository;
import com.m2e.authetication.repository.SystemProviderRepository;
import com.m2e.authetication.util.UtilityFunctions;
import com.m2e.model.sso.audit.SystemProvider;
import com.m2e.model.sso.base.CfoLoginHistory;
import com.m2e.model.sso.base.CorpUser;
import com.m2e.model.sso.base.ErrorMaintenance;
import com.m2e.utils.jwtutils.JwtUtil;
import com.m2e.utils.jwtutils.dto.UserAndCorp;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AuditLogService {

    @Autowired
    JwtUtil jwtUtil;

    @Autowired
    RCASService rcasService;

    @Autowired
    UtilityFunctions utilityFunctions;

    @Autowired
    CorpUserRepository corpUserRepository;

    @Autowired
    SystemProviderRepository systemProviderRepository;

    @Autowired
    ErrorMaintenanceRepository errorMaintenanceRepository;

    @Autowired
    CfoLoginHistoryMapper cfoLoginHistoryMapper;

    public ApiResponse<?> logSessionTimeOut(String auth, HttpServletRequest httpServletRequest) {
        log.info("logSessionTimeOut is executing.....");

        auditLog(auth, ErrMaintCode.LT10.name(), httpServletRequest);

        ApiResponse<?> apiResponse = new ApiResponse<>();
        apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1001.getValue()));

        return apiResponse;
    }

    public ApiResponse<?> logRegistrationNotComplete(String auth, HttpServletRequest httpServletRequest) {
        log.info("Registration is not Completed is executing.....");

        auditLog(auth, ErrMaintCode.LT24.name(), httpServletRequest);

        ApiResponse<?> apiResponse = new ApiResponse<>();
        apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1001.getValue()));

        return apiResponse;
    }

    private void auditLog(String auth, String errCode, HttpServletRequest httpServletRequest) {
        UserAndCorp userAndCorp = jwtUtil.extractUserIdAndCorpId(auth);

        log.info("auditLog is executing.....{} {}", userAndCorp.getUserId(), errCode);

        auth = jwtUtil.extractToken(auth);

        CorpUser corpUser = corpUserRepository.findByUserIdAndIsDeletedAndIsDeactivated(userAndCorp.getUserId(), false, false).orElse(null);
        QueryUserProfileResponse userProfile = (corpUser == null) ? rcasService.queryUserProfile(userAndCorp.getUserId(), userAndCorp.getCorpId(), httpServletRequest)
                : new QueryUserProfileResponse();

        SystemProvider systemProvider = (corpUser == null)
                ? systemProviderRepository.findByCode(RCASLoginProvider.fromName(userProfile.getProvider()).getProvider())
                : corpUser.getSystemProvider();

        ErrorMaintenance errorMaintenance = fetchErrorMaintenance(errCode, BizErrorCode.CFOAUTH1001.getValue());
        String clientIp = utilityFunctions.getRemoteIpAddr(httpServletRequest);
        CfoLoginHistory cfoLoginHistory = cfoLoginHistoryMapper.mapToNewCfoLoginHistory(errorMaintenance, corpUser,
                userAndCorp.getUserId(), systemProvider, auth, null, clientIp);

        log.info("MQ disabled; skipping audit log publish for userId={}", userAndCorp.getUserId());
    }

    private ErrorMaintenance fetchErrorMaintenance(String systemCode, String responseCode) {
        return errorMaintenanceRepository.findBySystemCodeAndErrorCategory(systemCode, "LOGINTYPE").orElseThrow(
                () -> new ResourceNotFoundException("Error Code not found in system due to mismatch systemCode: " + systemCode + " and responseCode: " + responseCode)
        );
    }
}
