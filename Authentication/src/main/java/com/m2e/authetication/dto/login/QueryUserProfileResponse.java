package com.m2e.authetication.dto.login;

import lombok.Data;
import lombok.Getter;

@Data
public class QueryUserProfileResponse {
    private String application;
    private String companyID;
    private String countryCode;
    private String mobileNo;
    private String provider;
    private String tokenIndi;
    private String tokenSerial;
    private String userID;
    private String icPassport;
    private String userName;
    private String userStatus;
    private String responseCode;
    private String email;
    private String authMode;

    public static final QueryUserProfileResponse DEFAULT_INSTANCE = new QueryUserProfileResponse();
}
