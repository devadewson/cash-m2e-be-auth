package com.m2e.authetication.dto.login;

import com.m2e.authetication.dto.s2u.S2UBaseRespDto;
import com.m2e.authetication.dto.s2u.generatepush.GeneratePushRespDto;
import lombok.Data;

@Data
public class RedirectLoginRespDto {
    private String userId;
    private String userName;
    private String companyId;
    private String countryCd;
    private String tokenId;
    private String accessToken;
    private String refreshToken;
    private String userStatus;
    private S2UBaseRespDto s2u;
}
