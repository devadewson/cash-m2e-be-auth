package com.m2e.authetication.dto.mobile.usersecretquestion;

import lombok.Data;

import java.util.Objects;

@Data
public class SecretQuestionRespDto {
    private String id;
    private String secretQuestion;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SecretQuestionRespDto respDto = (SecretQuestionRespDto) o;
        return Objects.equals(id, respDto.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
