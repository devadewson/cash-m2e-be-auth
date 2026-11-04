package com.m2e.authetication.dto.generatemobiletoken;

import lombok.Data;

@Data
public class GenerateMobileTokenReq {
    private String mobileUserId;
    private String mobileMainCorpId;
    private String mobileCorpId;
}
