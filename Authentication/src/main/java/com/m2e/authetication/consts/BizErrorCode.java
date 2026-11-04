package com.m2e.authetication.consts;

import lombok.Getter;

@Getter
public enum BizErrorCode {

    /** Error General exception. */
    CFOAUTH1000("99", "Internal Server Error"),
    CFOAUTH1001("0", "Success"),
    CFOAUTH1002("0", "RCAS Success"),
    CFOAUTH1003("401", "Unauthorized"),
    LOCKED("21", "Locked"),
    CFOAUTH1005("6", "User Not found"),
    CFOAUTH1006("1001", "Secret Question not being setup"),
    CFOAUTH1007("1002", "User not either softtoken or hardtoken"),
    CFOAUTH1008("1003", "User in cooling period"),
    CFOAUTH1009("31", "Exceeded Maximum Trying attempt"),
    CFOAUTH1010("403", "Token expired"),
    CFOAUTH1016("11", "Application code not found"),
    CFOAUTH1019("19", "Main Company is deactivated or deleted"),
    CFOAUTH1020("2", "Corp User Id is locked"),
    CFOAUTH1021("24", "Corp User Id is deleted"),
    CFOAUTH1022("22", "Corp User Id is inactive"),
    CFOAUTH1023("23", "Corp User Id is disabled"),
    CFOAUTH1024("1", "User Credential entered wrong"),
    CFOAUTH1025("4", "Password is expired"),
    CFOAUTH1027("13", "Empty Application Code"),
    CFOAUTH1028("14", "RCAS Login response return null"),
    CFOAUTH1029("15", "RCAS Login response return not allowed login response code"),
    CFOAUTH1030("16", "RCAS Login response Invalid User Status"),
    CFOAUTH1031("17", "RCAS Login response Invalid Access to Application"),
    CFOAUTH1032("18", "RCAS Login response Invalid Required Input"),
    CFOAUTH1033("19", "RCAS Login response System is currently not available"),
    WRONG_SECURITY_ANSWER("20", "Wrong security answer"),
    CFOAUTH1036("25", "User only allow to reset password once per day"),
    CFOAUTH1037("26", "Invalid Details"),
    CFOAUTH1038("3", "Password has been previously used"),
    CFOAUTH1039("27", "HSM ERROR"),
    CFOAUTH1040("29", "Session Timeout"),
    CFOAUTH1041("30", "Invalid OTP"),
    CFOAUTH1042("200", "User required to reset password"),
    CFOAUTH1043("44", "Corp User Id is deactivated"),
    CFOAUTH1044("1005", "Success, but is not onboard"),
    CFOAUTH1045("10", "Redirect Required"),
    CFOAUTH1046("12", "Redirect to default landing page required"),
    CFOAUTH1047("1004", "Initiate Challenge Failed.."),

    RSA_CHALLENGE_REQUIRED("CFOAUTH_RSA1", "RSA Challenge required"),
    RSA_ACTION_DENIED("CFOAUTH_RSA2", "RSA Action denied"),
    RSA_PREEMPTIVE_ANALYZE_REQUIRED("CFOAUTH_RSA3", "RSA Preemptive analyze required"),
    RSA_LOCKOUT("CFOAUTH_RSA4", "RSA Lockout"),
    RSA_SESSION_EXPIRED("CFOAUTH_RSA6", "RSA Session expired"),

    CFOAUTH1011("CFOAUTH1011", "Database Exception"),
    CFOAUTH1012("CFOAUTH1012", "Service Down Exception"),
    CFOAUTH1013("CFOAUTH1013", "Database down"),
    CFOAUTH1014("CFOAUTH1014", "JSon wrong format"),
    CFOAUTH1017("400", "Bad Request"),
    CFOAUTH1018("404", "Resource not found");

    final String value;
    final String description;

    BizErrorCode(String value, String description) {
        this.value = value;
        this.description = description;
    }

    public static BizErrorCode fromValue(String value) {
        for (BizErrorCode code : BizErrorCode.values()) {
            if (code.getValue().equals(value)) {
                return code;
            }
        }
        return null;
    }
}
