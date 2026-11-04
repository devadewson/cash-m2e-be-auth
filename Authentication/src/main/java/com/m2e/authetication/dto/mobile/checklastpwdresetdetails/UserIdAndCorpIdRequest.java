package com.m2e.authetication.dto.mobile.checklastpwdresetdetails;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserIdAndCorpIdRequest {
    private String userId;
    private String corpId;
}
