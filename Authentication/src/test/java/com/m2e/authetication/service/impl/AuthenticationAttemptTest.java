package com.m2e.authetication.service.impl;

import com.m2e.authetication.consts.UserAttemptType;
import com.m2e.authetication.dto.common.CommonResponse;
import com.m2e.authetication.repository.UserAttemptCountRepository;
import com.m2e.authetication.service.RCASService;
import com.m2e.model.sso.base.UserAttemptCount;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthenticationAttemptTest {
    AuthenticationServiceImpl service;
    RCASService rcas;
    UserAttemptCountRepository attempts;
    HttpServletRequest request;

    @BeforeEach
    void setup() {
        service = new AuthenticationServiceImpl();
        rcas = mock(RCASService.class);
        attempts = mock(UserAttemptCountRepository.class);
        request = mock(HttpServletRequest.class);
        service.rcasService = rcas;
        service.userAttemptCountRepository = attempts;
    }

    CommonResponse response(String code) {
        CommonResponse response = new CommonResponse();
        response.setResponseCode(code);
        return response;
    }

    UserAttemptCount counter(UserAttemptType type, int count) {
        UserAttemptCount attempt = new UserAttemptCount();
        attempt.setCounter(count);
        when(attempts.findByUserIdAndTypeAndUpdatedToday("USER", type.name())).thenReturn(Optional.of(attempt));
        return attempt;
    }

    @Test
    void firstInvalidOtpDoesNotLock() {
        counter(UserAttemptType.S2U_LOGIN_FAILED, 0);
        assertEquals("30", service.maxAttemptS2uOrHardtokenOtp("USER", "CORP", "30", request).getMsgHeader().getResponseCode());
        verifyNoInteractions(rcas);
    }

    @Test
    void thirdInvalidOtpLocksWithCompanyId() {
        counter(UserAttemptType.S2U_LOGIN_FAILED, 2);
        when(rcas.rcasUpdateStatus("USER", "CORP", 1, request)).thenReturn(response("0"));
        assertEquals("21", service.maxAttemptS2uOrHardtokenOtp("USER", "CORP", "30", request).getMsgHeader().getResponseCode());
        verify(rcas).rcasUpdateStatus("USER", "CORP", 1, request);
    }

    @Test
    void rejectedLockDoesNotReportLocked() {
        counter(UserAttemptType.S2U_LOGIN_FAILED, 2);
        when(rcas.rcasUpdateStatus("USER", "CORP", 1, request)).thenReturn(response("97"));
        assertEquals("97", service.maxAttemptS2uOrHardtokenOtp("USER", "CORP", "30", request).getMsgHeader().getResponseCode());
    }

    @Test
    void serviceFailureDoesNotConsumeOtpAttempt() {
        assertEquals("99", service.maxAttemptS2uOrHardtokenOtp("USER", "CORP", "99", request).getMsgHeader().getResponseCode());
        verifyNoInteractions(attempts, rcas);
    }

    @Test
    void unlockResetsPasswordAndOtpCounters() {
        UserAttemptCount password = counter(UserAttemptType.LOGIN_FAILED, 3);
        UserAttemptCount otp = counter(UserAttemptType.S2U_LOGIN_FAILED, 7);
        when(rcas.rcasUpdateStatus("USER", "CORP", 0, request)).thenReturn(response("0"));
        service.updateStatus("USER", "CORP", 0, request);
        assertEquals(0, password.getCounter());
        assertEquals(0, otp.getCounter());
        assertEquals(1, service.recordLoginFailedAttempt("USER"));
    }

    @Test
    void rejectedUnlockDoesNotResetAttempts() {
        when(rcas.rcasUpdateStatus("USER", "CORP", 0, request)).thenReturn(response("97"));
        assertEquals("97", service.updateStatus("USER", "CORP", 0, request).getResponseCode());
        verifyNoInteractions(attempts);
    }

    @Test
    void blankCompanyIdDoesNotSendRequest() {
        assertThrows(IllegalArgumentException.class, () -> service.updateStatus("USER", "", 1, request));
        verifyNoInteractions(rcas);
    }
}
