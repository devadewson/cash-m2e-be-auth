package com.m2e.authetication.dto.login;

import lombok.*;

@Data
public class VerifySimpleLoginResponse {
    private String userId;
    private String companyId;
    private String deviceId;
    private String email;
    private String applicationId;
    private String passwordAgeRemaining;
    private String tokenIndi;
    private String userStatus;
    private String responseCode;

    public static final VerifySimpleLoginResponse DEFAULT_INSTANCE = new VerifySimpleLoginResponse();
}
