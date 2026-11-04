package com.m2e.authetication.dto.secretquestion;

import lombok.Data;

import java.util.List;

@Data
public class SecretQuestionHeaderResp {
    private String status;
    private String message;
    private List<SecretQuestionApiResp> secretQuestion;

    public static final SecretQuestionHeaderResp DEFAULT_INSTANCE = new SecretQuestionHeaderResp();
}
