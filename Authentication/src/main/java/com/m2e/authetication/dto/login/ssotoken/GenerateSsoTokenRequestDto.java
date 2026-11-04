package com.m2e.authetication.dto.login.ssotoken;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GenerateSsoTokenRequestDto {
    private Meta meta;
    private RedirectDetailsReqDto data;
}
