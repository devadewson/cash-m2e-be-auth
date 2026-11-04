package com.m2e.authetication.dto.login;

import lombok.Data;

@Data
public class RedirectPayloadReqDto {
    private String companyId;
    private String userId;
    private String token;
    private String ssoToken2;
    private String loginDt;
}
