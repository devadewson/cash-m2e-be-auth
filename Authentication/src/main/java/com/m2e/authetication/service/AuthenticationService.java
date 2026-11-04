package com.m2e.authetication.service;

import com.m2e.authetication.dto.activateuser.ActivateUserReqDto;
import com.m2e.authetication.dto.changepassword.ChangePasswordRequest;
import com.m2e.authetication.dto.common.ApiResponse;
import com.m2e.authetication.dto.common.CommonResponse;
import com.m2e.authetication.dto.common.UserIdRequest;
import com.m2e.authetication.dto.forgotpassword.ForgotPasswordReqDto;
import com.m2e.authetication.dto.generatemobiletoken.GenerateMobileTokenReq;
import com.m2e.authetication.dto.generatemobiletoken.GenerateMobileTokenResp;
import com.m2e.authetication.dto.hardtokenotp.VerifyHardtokenOtpReqDto;
import com.m2e.authetication.dto.login.LoginRequestDto;
import com.m2e.authetication.dto.login.QueryUserProfileResponse;
import com.m2e.authetication.dto.login.SecretQuestionDto;
import com.m2e.authetication.dto.refreshtoken.RefreshTokenReq;
import com.m2e.authetication.dto.refreshtoken.RefreshTokenResp;
import com.m2e.authetication.dto.regeneratetoken.RegenerateTokenReq;
import com.m2e.authetication.dto.regeneratetoken.RegenerateTokenResp;
import com.m2e.authetication.dto.secretquestion.SetupSecretQuestionReqDto;
import com.m2e.authetication.dto.secretquestion.UserSecretQuestionRequestDto;
import com.m2e.authetication.dto.secretquestion.UserSecretQuestionResponseDto;
import com.m2e.authetication.dto.verifyserial.ValidateHardtokenSerialReqDto;
import jakarta.servlet.http.HttpServletRequest;
import lombok.SneakyThrows;
import org.springframework.transaction.annotation.Transactional;

public interface AuthenticationService {
    @SneakyThrows
    @Transactional
    ApiResponse<?> login(LoginRequestDto loginRequest, HttpServletRequest httpServletRequest);

    ApiResponse<?> changePassword(String auth, ChangePasswordRequest changePasswordRequest, HttpServletRequest httpServletRequest);

    void logPasswordResetAttempt(String userId, String userAttemptType);

    ApiResponse<?> validateHardtokenSerial(String auth, ValidateHardtokenSerialReqDto validateSerialnoRequest, HttpServletRequest httpServletRequest);

    @SneakyThrows
    ApiResponse<?> validateHardtokenOtp(String auth, VerifyHardtokenOtpReqDto req, HttpServletRequest httpServletRequest);

    void validateHardTokenAuditLog(String userId, QueryUserProfileResponse userProfile, String responseCode,
                                   String auth, HttpServletRequest httpServletRequest);

    void updateUserToken(String jwt, String refreshToken);

    @SneakyThrows
    ApiResponse<?> activateUser(String auth, ActivateUserReqDto activateUserRequest, HttpServletRequest httpServletRequest);

    CommonResponse updateStatus(String userId, Integer status, HttpServletRequest httpServletRequest);

    ApiResponse<?> logout(String auth, HttpServletRequest httpServletRequest);

    @SneakyThrows
    ApiResponse<?> checkForgotPasswordUser(ForgotPasswordReqDto request, HttpServletRequest httpServletRequest);

    @SneakyThrows
    ApiResponse<?> forgotPassword(ForgotPasswordReqDto forgotPasswordRequest, HttpServletRequest httpServletRequest);

    @Transactional
    @SneakyThrows
    ApiResponse<UserSecretQuestionResponseDto> userSecretQuestion(UserSecretQuestionRequestDto request, HttpServletRequest httpServletRequest);

    ApiResponse<?> maxAttemptPassword(String userId, HttpServletRequest httpServletRequest);

    @Transactional
    ApiResponse<RefreshTokenResp> refreshToken(String auth, RefreshTokenReq refreshTokenReq, HttpServletRequest httpServletRequest);

    @Transactional
    @SneakyThrows
    ApiResponse<RegenerateTokenResp> regenerateAccessToken(String token, RegenerateTokenReq request, HttpServletRequest httpServletRequest);

    @Transactional
    ApiResponse<GenerateMobileTokenResp> generateMobileToken(GenerateMobileTokenReq request);

    @SneakyThrows
    @Transactional
    ApiResponse<?> loginWithSecretQuestion(String jwtToken, SecretQuestionDto secretQuestion, HttpServletRequest httpServletRequest);

    ApiResponse<Void> updateResetPasswordDate(UserIdRequest request);

    ApiResponse<?> externalConstructLoginResponse(String auth, HttpServletRequest httpServletRequest);
}
