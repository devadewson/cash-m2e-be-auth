package com.m2e.authetication.dto.mobile.validatesecretquestion;

import lombok.Data;

@Data
public class MobileValidateSecretQuestionRespDto {
    private boolean status;
    private boolean max;
    private int attemptNumber;

    public static final MobileValidateSecretQuestionRespDto DEFAULT_INSTANCE = new MobileValidateSecretQuestionRespDto();
}
