package com.m2e.authetication.dto.secretquestion;

import lombok.*;

@Data
public class SecretQuestionsDto {
    private String questionId;
    private String answer;
    private String corpId;
    private String userId;
}
