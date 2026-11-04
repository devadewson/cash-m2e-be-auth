package com.m2e.authetication.dto.login.ssotoken;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Meta {
    private Enc enc;
    private String aud;
    private Integer exp;
    private String source;
}
