package com.m2e.authetication.dto;

import com.m2e.authetication.dto.login.RedirectLoginRespDto;
import com.m2e.authetication.dto.s2u.generatepush.GeneratePushRespDto;
import com.m2e.model.sso.base.CfoLoginHistory;
import com.m2e.model.sso.base.CorpUser;
import lombok.Data;

@Data
public class CheckUserStatusRespDto {

    private String errorCode;
    private RedirectLoginRespDto redirectLoginRespDto;
    private CorpUser corpUser;
    private CfoLoginHistory cfoLoginHistory;
    private String accessToken;
    private String refreshToken;
}
