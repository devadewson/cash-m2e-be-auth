package com.m2e.authetication.dto.generatemobiletoken;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GenerateMobileTokenResp {
    private String jwtToken;
}
