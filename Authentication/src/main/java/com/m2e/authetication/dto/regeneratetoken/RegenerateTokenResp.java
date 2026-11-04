package com.m2e.authetication.dto.regeneratetoken;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Data
@AllArgsConstructor
public class RegenerateTokenResp {
    private String accessToken;
    private String deviceTokenCookie;
    private String rsaTransactionId;
}
