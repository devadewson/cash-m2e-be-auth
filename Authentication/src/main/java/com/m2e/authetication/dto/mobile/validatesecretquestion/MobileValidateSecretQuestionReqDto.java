package com.m2e.authetication.dto.mobile.validatesecretquestion;

import lombok.Data;

@Data
public class MobileValidateSecretQuestionReqDto {
    private String userId;
    private String secretQuestion;
    private String secretAnswer;
    private String corpId;
}
