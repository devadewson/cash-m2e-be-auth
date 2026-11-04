package com.m2e.authetication.consts;

import lombok.Getter;

import java.util.Map;

@Getter
public enum UserStatus {
    NEW("24", "NEW", true),
    ACTIVE("0","ACTIVE", true),
    INACTIVE("22","INACTIVE", false),
    DISABLED("23","DISABLED", false),
    LOCKED("21","LOCKED", false),
    TERMINATED("20","TERMINATED", false),
    REJECTED("25","REJECTED", false),
    PENDING("26","PENDING", false),
    KILL_SWITCH_ACTIVATED("24","KILL_SWITCH_ACTIVATED", false);


    final String code;
    final String description;
    final boolean ableToLogin;

    UserStatus(String code,String description, boolean ableToLogin){
        this.code = code;
        this.description = description;
        this.ableToLogin = ableToLogin;
    }

    public static final Map<String, UserStatus> codeToStatus = Map.of(
            UserStatus.NEW.description, UserStatus.NEW,
            UserStatus.ACTIVE.description, UserStatus.ACTIVE,
            UserStatus.INACTIVE.description, UserStatus.INACTIVE,
            UserStatus.DISABLED.description, UserStatus.DISABLED,
            UserStatus.LOCKED.description, UserStatus.LOCKED,
            UserStatus.TERMINATED.description, UserStatus.TERMINATED,
            UserStatus.REJECTED.description, UserStatus.REJECTED,
            UserStatus.PENDING.description, UserStatus.PENDING
    );

}
