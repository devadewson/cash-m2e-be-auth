package com.m2e.authetication.dto.changepassword;

import lombok.Data;

@Data
public class ForceChangeStaticPwdReqDto {
    private String companyId;
    private String userId;
    private String newPassword;
    private String oldPassword;
    private String nonce;
    private String oldPinLength;
    private String newPinLength;
}
