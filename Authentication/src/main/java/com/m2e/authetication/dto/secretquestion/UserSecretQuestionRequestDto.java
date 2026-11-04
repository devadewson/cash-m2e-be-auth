package com.m2e.authetication.dto.secretquestion;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class UserSecretQuestionRequestDto {
    private String userId;
    private String companyId;
}
