package com.m2e.authetication.consts;

import lombok.Getter;

@Getter
public enum UserAttemptType {

    RESET_PASSWORD_SUCCESS,
    RESET_PASSWORD_FAILED,

    FORGOT_PASSWORD_SUCCESS,
    FORGOT_PASSWORD_FAILED,

    S2U_LOGIN_SUCCESS,
    S2U_LOGIN_FAILED,

    LOGIN_FAILED,
    ;
}
