package com.m2e.authetication.dto.refreshtoken;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RefreshTokenResp {
    private String accessToken;
    private String refreshToken;
}
