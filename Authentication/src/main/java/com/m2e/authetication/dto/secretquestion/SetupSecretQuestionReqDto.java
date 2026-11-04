package com.m2e.authetication.dto.secretquestion;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

import com.m2e.authetication.dto.mobile.usersecretquestion.CorpAndUserId;

@Data
public class SetupSecretQuestionReqDto {
    @NotNull(message = "secretQuestions cannot be empty") @NotBlank(message = "secretQuestions cannot be blank")
    private List<SecretQuestionsDto> secretQuestions = new ArrayList<>();
    
    private List<CorpAndUserId> corpIdAndUserIds = new ArrayList<>();

	private String sourceFrom;
}
