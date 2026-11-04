package com.m2e.authetication.dto.secretquestion;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class UserSecretQuestionResponseDto {
    private String secretQuestionId;
    private String secretQuestionName;
}
