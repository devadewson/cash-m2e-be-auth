package com.m2e.authetication.service;

import com.m2e.authetication.dto.changepassword.ChangePasswordRequest;
import com.m2e.authetication.dto.common.CommonResponse;
import com.m2e.authetication.dto.login.LoginRequestDto;
import com.m2e.authetication.dto.login.QueryUserProfileResponse;
import com.m2e.authetication.dto.login.VerifySimpleLoginResponse;
import com.m2e.authetication.dto.verifyserial.ValidateHardtokenSerialReqDto;
import com.m2e.model.sso.base.CorpUser;
import jakarta.servlet.http.HttpServletRequest;

public interface RCASService {
    QueryUserProfileResponse queryUserProfile(String userId, HttpServletRequest request);
    QueryUserProfileResponse queryUserProfile(String userId, String companyId, HttpServletRequest request);

    VerifySimpleLoginResponse rcasVerifySimpleLogin(LoginRequestDto loginRequest, QueryUserProfileResponse userProfile, HttpServletRequest request);

    CommonResponse changeStaticPassword(String userId, String companyId, ChangePasswordRequest changePasswordRequest, HttpServletRequest request);

    CommonResponse changeStaticPassword(String userId, ChangePasswordRequest changePasswordRequest, CorpUser corpUser, HttpServletRequest request);

    CommonResponse rcasValidateHardToken(String companyId, String userId, String token, HttpServletRequest request);

    CommonResponse generateStaticPwd(String userId, String companyId, HttpServletRequest request);

    CommonResponse validateHardTokenSerial(String userId, ValidateHardtokenSerialReqDto validateSerialnoRequest, HttpServletRequest request);

    CommonResponse rcasUpdateStatus(String userId, String companyId, Integer status, HttpServletRequest request);
}
