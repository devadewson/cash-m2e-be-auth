package com.m2e.authetication.dto.hardtokenotp;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class ValidateHardTokenRedirectRes extends ValidateHardTokenRes{
    private List<ApplicationRoleResDto> applicationList;
}
