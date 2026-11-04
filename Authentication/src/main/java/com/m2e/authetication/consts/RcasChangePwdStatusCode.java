package com.m2e.authetication.consts;

import lombok.Getter;

import java.util.Arrays;

@Getter
public enum RcasChangePwdStatusCode {

    SUCCESSFUL("Successful", "0", UserAttemptType.RESET_PASSWORD_SUCCESS) {
        @Override
        public String getErrorAuditLog(boolean isSelfChangePwd) {
            return isSelfChangePwd ? ErrMaintCode.LT28.name() : ErrMaintCode.LT12.name();
        }
    },
    WRONG_CREDENTIAL("Wrong Credential", "1", UserAttemptType.RESET_PASSWORD_FAILED) {
        @Override
        public String getErrorAuditLog(boolean isSelfChangePwd) {
            return ErrMaintCode.LT02.name();
        }
    },
    PASSWORD_USED("Password Used", "3", UserAttemptType.RESET_PASSWORD_FAILED) {
        @Override
        public String getErrorAuditLog(boolean isSelfChangePwd) {
            return ErrMaintCode.LT21.name();
        }
    },
    INVALID_USER_STATUS("Invalid User Status", "5", UserAttemptType.RESET_PASSWORD_FAILED) {
        @Override
        public String getErrorAuditLog(boolean isSelfChangePwd) {
            return ErrMaintCode.LT05.name();
        }
    },
    USER_NOT_FOUND("User Not Found", "6", UserAttemptType.RESET_PASSWORD_FAILED) {
        @Override
        public String getErrorAuditLog(boolean isSelfChangePwd) {
            return ErrMaintCode.LT04.name();
        }
    },
    DELETED("User has been deleted", "20", UserAttemptType.RESET_PASSWORD_FAILED) {
        @Override
        public String getErrorAuditLog(boolean isSelfChangePwd) {
            return ErrMaintCode.LT04.name();
        }
    },
    LOCKED("User is Locked", "21", UserAttemptType.RESET_PASSWORD_FAILED) {
        @Override
        public String getErrorAuditLog(boolean isSelfChangePwd) {
            return ErrMaintCode.LT15.name();
        }
    },
    INACTIVE("User is Inactive", "22", UserAttemptType.RESET_PASSWORD_FAILED) {
        @Override
        public String getErrorAuditLog(boolean isSelfChangePwd) {
            return ErrMaintCode.LT05.name();
        }
    },
    DISABLED("User has been disabled", "23", UserAttemptType.RESET_PASSWORD_FAILED) {
        @Override
        public String getErrorAuditLog(boolean isSelfChangePwd) {
            return ErrMaintCode.LT06.name();
        }
    },
    INVALID_PIN_CHARACTER("Invalid PIN Character", "53", UserAttemptType.RESET_PASSWORD_FAILED) {
        @Override
        public String getErrorAuditLog(boolean isSelfChangePwd) {
            return ErrMaintCode.LT02.name();
        }
    },
    INVALID_PIN_LENGTH("Invalid PIN Length", "54", UserAttemptType.RESET_PASSWORD_FAILED) {
        @Override
        public String getErrorAuditLog(boolean isSelfChangePwd) {
            return ErrMaintCode.LT02.name();
        }
    },
    HSM_ERROR("HSM Error", "95", UserAttemptType.RESET_PASSWORD_FAILED) {
        @Override
        public String getErrorAuditLog(boolean isSelfChangePwd) {
            return ErrMaintCode.LT31.name();
        }
    },
    INVALID_INPUT("Invalid Required Input", "97", UserAttemptType.RESET_PASSWORD_FAILED) {
        @Override
        public String getErrorAuditLog(boolean isSelfChangePwd) {
            return ErrMaintCode.LT21.name();
        }
    },
    SYSTEM_UNAVAILABLE("System is Currently Not Available", "98", UserAttemptType.RESET_PASSWORD_FAILED) {
        @Override
        public String getErrorAuditLog(boolean isSelfChangePwd) {
            return ErrMaintCode.LT31.name();
        }
    },
    UNKNOWN_ERROR("Unknown Error", "99", UserAttemptType.RESET_PASSWORD_FAILED) {
        @Override
        public String getErrorAuditLog(boolean isSelfChangePwd) {
            return ErrMaintCode.LT31.name();
        }
    },
    DEFAULT("Default to not found", "", UserAttemptType.RESET_PASSWORD_FAILED) {
        @Override
        public String getErrorAuditLog(boolean isSelfChangePwd) {
            return null;
        }
    };

    final String desc;
    final String code;
    final UserAttemptType userAttemptType;

    RcasChangePwdStatusCode(String desc, String code, UserAttemptType userAttemptType) {
        this.desc = desc;
        this.code = code;
        this.userAttemptType = userAttemptType;
    }

    public static RcasChangePwdStatusCode fromCode(String code) {
        return Arrays.stream(values())
                .filter(status -> status.code.equals(code))
                .findFirst()
                .orElse(DEFAULT);
    }

    public abstract String getErrorAuditLog(boolean isSelfChangePwd);
}
