package com.m2e.authetication.dto.hardtokenotp;

import lombok.Data;

@Data
public class RcasVerifyTokenOtpReqDto {
    private String userId;
    private String companyId;
    private String tokenOTP;
}
