package com.m2e.authetication.consts;

import lombok.Getter;

@Getter
public enum SecurityPolicyMaint {

    AUTH_POLICIES_IDLE_SESSION_TIMEOUT("Authorization  Policies", "81002"),
    AUTH_POLICIES_IDLE_SESSION_TIMEOUT_GRACE_PERIOD("Authorization  Policies", "81030"),
    AUTH_POLICIES_JWT_TOKEN_TIMEOUT("Authorization  Policies", "81032"),
    AUTH_POLICIES_ABSOLUTE_SESSION_TIMEOUT("Authorization  Policies", "81035"),
    AUTH_POLICIES_ABSOLUTE_TIMEOUT_GRACE_PERIOD("Authorization  Policies", "81031")
    ;


    final String category;
    final String code;

    SecurityPolicyMaint(String category, String code) {
        this.category = category;
        this.code = code;
    }
}
