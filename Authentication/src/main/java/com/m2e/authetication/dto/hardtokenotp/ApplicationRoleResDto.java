package com.m2e.authetication.dto.hardtokenotp;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ApplicationRoleResDto {
    private String application;
    private String applicationCode;
    private String applicationURL;
}
