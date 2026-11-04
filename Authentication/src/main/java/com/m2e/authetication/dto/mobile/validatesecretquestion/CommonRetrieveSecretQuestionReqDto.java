package com.m2e.authetication.dto.mobile.validatesecretquestion;

import lombok.Data;

@Data
public class CommonRetrieveSecretQuestionReqDto {
	private String userId;
	private String lang;
	private boolean randomSQ;
}
