package com.m2e.authetication.dto.secretquestion;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class SecretQuestionApiResp {
    private String id;
    private String secretQuestion;
}
