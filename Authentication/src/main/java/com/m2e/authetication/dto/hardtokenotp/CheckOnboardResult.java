package com.m2e.authetication.dto.hardtokenotp;

import com.m2e.model.sso.base.CorpUser;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class CheckOnboardResult {
    private boolean onboarded;
    private CorpUser corpUser;
    private List<ApplicationRoleResDto> applicationRoles;
}
