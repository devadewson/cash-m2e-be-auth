package com.m2e.authetication.dto.mobile.usersecretquestion;

import lombok.Data;

@Data
public class MobileUserSecretQuestionReqDto {
    private String userId;
    private String idNumber;
    private String lang;
    private String corpId;
}
