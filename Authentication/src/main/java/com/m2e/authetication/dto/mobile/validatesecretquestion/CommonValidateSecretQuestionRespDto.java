package com.m2e.authetication.dto.mobile.validatesecretquestion;

import lombok.Data;

@Data
public class CommonValidateSecretQuestionRespDto {
    private boolean status;
    private boolean max;
    private int attemptNumber;

    public static final CommonValidateSecretQuestionRespDto DEFAULT_INSTANCE = new CommonValidateSecretQuestionRespDto();
}
