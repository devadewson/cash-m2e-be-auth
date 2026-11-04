package com.m2e.authetication.dto.secretquestion;

import lombok.Data;

@Data
public class SetupSecretQuestionApiReq {
        private String corpId;
        private String idNumber;
        private String userId;
        private String secretQuestionOne;
        private String secretAnswerOne;
        private String secretQuestionTwo;
        private String secretAnswerTwo;
        private String secretQuestionThree;
        private String secretAnswerThree;
}
