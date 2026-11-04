package com.m2e.authetication.dto.mobile.usersecretquestion;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class SecretQuestionApiResponse {
   private Object msgHeader;
   private Object msgBody;
   
   public static final SecretQuestionApiResponse DEFAULT_INSTANCE = new SecretQuestionApiResponse();
}
