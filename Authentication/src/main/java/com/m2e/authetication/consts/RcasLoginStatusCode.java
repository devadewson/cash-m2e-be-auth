package com.m2e.authetication.consts;

import lombok.Getter;

import java.util.Arrays;
import java.util.List;

@Getter
public enum RcasLoginStatusCode {

    NEW("New", "0", BizErrorCode.CFOAUTH1001, ErrMaintCode.LT01) {
        @Override
        public String getUserStatus(String status) {
            return UserStatus.NEW.getDescription();
        }
    },
    ACTIVE("Active", "0", BizErrorCode.CFOAUTH1001, ErrMaintCode.LT01) {
        @Override
        public String getUserStatus(String status) {
            return UserStatus.ACTIVE.getDescription();
        }
    },
    WRONG_CREDENTIAL("Wrong Credential", "1", BizErrorCode.CFOAUTH1024, ErrMaintCode.LT02) {
        @Override
        public String getUserStatus(String status) {
            return status != null ? status.toUpperCase() : null;
        }
    },
    EXCEED_LOGIN_ATTEMPT("Locked", "2", BizErrorCode.CFOAUTH1020, ErrMaintCode.LT03) {
        @Override
        public String getUserStatus(String status) {
            return UserStatus.LOCKED.getDescription();
        }
    },
    USER_NOT_FOUND("User Not Found", "6", BizErrorCode.CFOAUTH1005, ErrMaintCode.LT04) {
        @Override
        public String getUserStatus(String status) {
            return status != null ? status.toUpperCase() : null;
        }
    },
    DELETED("Deleted", "20", BizErrorCode.CFOAUTH1005, ErrMaintCode.LT04) {
        @Override
        public String getUserStatus(String status) {
            return UserStatus.TERMINATED.getDescription();
        }
    },
    LOCKED("Locked", "21", BizErrorCode.CFOAUTH1020, ErrMaintCode.LT15) {
        @Override
        public String getUserStatus(String status) {
            return UserStatus.LOCKED.getDescription();
        }
    },
    INACTIVE("Inactive", "22", BizErrorCode.CFOAUTH1022, ErrMaintCode.LT05) {
        @Override
        public String getUserStatus(String status) {
            return UserStatus.INACTIVE.getDescription();
        }
    },
    DISABLED("Disabled", "23", BizErrorCode.CFOAUTH1023, ErrMaintCode.LT06) {
        @Override
        public String getUserStatus(String status) {
            return UserStatus.DISABLED.getDescription();
        }
    },
    INVALID_PIN_CHARACTER("Invalid Pin Character", "53", BizErrorCode.CFOAUTH1024, ErrMaintCode.LT02) {
        @Override
        public String getUserStatus(String status) {
            return status != null ? status.toUpperCase() : null;
        }
    },
    HSM_ERROR("HSM Error", "95", BizErrorCode.CFOAUTH1039, ErrMaintCode.LT31) {
        @Override
        public String getUserStatus(String status) {
            return status != null ? status.toUpperCase() : null;
        }
    },
    SYSTEM_UNAVAILABLE("System Unavailable", "98", BizErrorCode.CFOAUTH1033, ErrMaintCode.LT31) {
        @Override
        public String getUserStatus(String status) {
            return status != null ? status.toUpperCase() : null;
        }
    },
    UNKNOWN_ERROR("Unknown Error", "99", BizErrorCode.CFOAUTH1033, ErrMaintCode.LT31) {
        @Override
        public String getUserStatus(String status) {
            return status != null ? status.toUpperCase() : null;
        }
    },
    RESET_PASSWORD("Reset Password", "200", BizErrorCode.CFOAUTH1025, ErrMaintCode.LT01) {
        @Override
        public String getUserStatus(String status) {
            return status != null ? status.toUpperCase() : null;
        }
    },
    NEW_USER_RESET_PASSWORD("Reset Password", "201", BizErrorCode.CFOAUTH1025, ErrMaintCode.LT01) {
        @Override
        public String getUserStatus(String status) {
            return status != null ? status.toUpperCase() : null;
        }
    },
    KILL_SWITCH_ACTIVATED("Kill Switch Activated", "24", BizErrorCode.CFOAUTH1043, ErrMaintCode.LT36) {
        @Override
        public String getUserStatus(String status) {
            return UserStatus.KILL_SWITCH_ACTIVATED.getDescription();
        }
    },
    // Default to not found
    DEFAULT("Default to not found", "", BizErrorCode.CFOAUTH1000, null) {
        @Override
        public String getUserStatus(String status) {
            return status != null ? status.toUpperCase() : null;
        }
    };

    final String desc;
    final String code;
    final BizErrorCode errorCode;
    final ErrMaintCode errorStatusCode;

    RcasLoginStatusCode(String desc, String code, BizErrorCode errorCode, ErrMaintCode errorStatusCode) {
        this.desc = desc;
        this.code = code;
        this.errorCode = errorCode;
        this.errorStatusCode = errorStatusCode;
    }

    public static List<String> getNegativeCaseCodes() {
        return List.of(
                WRONG_CREDENTIAL.getCode(),
                EXCEED_LOGIN_ATTEMPT.getCode(),
                USER_NOT_FOUND.getCode(),
                DELETED.getCode(),
                LOCKED.getCode(),
                INACTIVE.getCode(),
                DISABLED.getCode(),
                HSM_ERROR.getCode(),
                SYSTEM_UNAVAILABLE.getCode(),
                UNKNOWN_ERROR.getCode(),
                INVALID_PIN_CHARACTER.getCode(),
                KILL_SWITCH_ACTIVATED.getCode()
        );
    }

    public static List<String> getPositiveCaseCodes() {
        return List.of(
                NEW.getCode(),
                ACTIVE.getCode(),
                RESET_PASSWORD.getCode(),
                NEW_USER_RESET_PASSWORD.getCode()
        );
    }

    public static RcasLoginStatusCode fromCode(String code) {
        return Arrays.stream(values())
                .filter(status -> status.code.equals(code))
                .findFirst()
                .orElse(DEFAULT);
    }

    public abstract String getUserStatus(String status);

}
