package com.m2e.authetication.service;

import com.m2e.authetication.dto.login.QueryUserProfileResponse;
import com.m2e.authetication.dto.mobile.validatesecretquestion.CommonValidateSecretQuestionRespDto;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@Service
@Scope("prototype")
@Slf4j
public class ResetPasswordJourneyValidClearance {
    @Autowired
    RCASService rcasService;

    @Autowired
    CommonService commonService;

    private CountDownLatch counter;

    private static final short NUMBER_OF_CRITERIAS = 3;

    private QueryUserProfileResponse userProfileResponse;

    public void validate(String userId, String idNumber, String question, String answer, HttpServletRequest httpServletRequest) {
        this.counter = new CountDownLatch(NUMBER_OF_CRITERIAS);
        this.userProfileResponse = this.queryUserProfileResponse(userId,httpServletRequest); // Store response
        validateUserId(userProfileResponse);
    }

    private QueryUserProfileResponse queryUserProfileResponse(String userId, HttpServletRequest httpServletRequest) {
        return rcasService.queryUserProfile(userId, httpServletRequest);
    }

    public QueryUserProfileResponse getUserProfileResponse() {
        return userProfileResponse;
    }

    private void validateIDNumber(final QueryUserProfileResponse response, String idNumber) {
        log.info("Reset Password Journey, starts to validate ID Number");

        if (response == null) return;
        if (response.getIcPassport() == null) return;
        if (response.getIcPassport().equalsIgnoreCase(idNumber)) counter.countDown();
        if (!response.getIcPassport().equalsIgnoreCase(idNumber)) log.warn("Reset Password Journey, failed to validate ID Number");
    }

    private void validateUserId(QueryUserProfileResponse response) {
        if (response == null) {
            log.error("Reset Password Journey, Unable to find a User in RCAS given that the entire Query User Profile is null");
            return;
        }

        if (response.getUserID() == null) {
            log.error("Reset Password Journey, Unable to find a User in RCAS given that User Id is null");
            return;
        }

        if (response != null) counter.countDown();
    }

    public boolean isClear() {
        try {
            counter.await(1500, TimeUnit.MILLISECONDS);
            if (counter.getCount() == 0) return true;
            log.warn("Reset Password Journey, not all condition is met");
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Reset Password Journey, time-out to release Latch");
            return false;
        }
    }
}
