package com.m2e.authetication.controller;

import com.m2e.authetication.dto.activateuser.ActivateUserReqDto;
import com.m2e.authetication.dto.changepassword.ChangePasswordRequest;
import com.m2e.authetication.dto.common.ApiResponse;
import com.m2e.authetication.dto.forgotpassword.ForgotPasswordReqDto;
import com.m2e.authetication.dto.generatemobiletoken.GenerateMobileTokenReq;
import com.m2e.authetication.dto.generatemobiletoken.GenerateMobileTokenResp;
import com.m2e.authetication.dto.hardtokenotp.ValidateHardTokenRedirectRes;
import com.m2e.authetication.dto.hardtokenotp.ValidateHardTokenRes;
import com.m2e.authetication.dto.hardtokenotp.VerifyHardtokenOtpReqDto;
import com.m2e.authetication.dto.login.LoginRequestDto;
import com.m2e.authetication.dto.login.LoginResponseDto;
import com.m2e.authetication.dto.login.RedirectLoginRespDto;
import com.m2e.authetication.dto.login.SecretQuestionDto;
import com.m2e.authetication.dto.refreshtoken.RefreshTokenReq;
import com.m2e.authetication.dto.refreshtoken.RefreshTokenResp;
import com.m2e.authetication.dto.regeneratetoken.RegenerateTokenReq;
import com.m2e.authetication.dto.regeneratetoken.RegenerateTokenResp;
import com.m2e.authetication.dto.common.UserIdRequest;
import com.m2e.authetication.dto.verifyserial.ValidateHardtokenSerialReqDto;
import com.m2e.authetication.service.AuthenticationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(
        name = "Authentication REST APIs for M2E Single Sign On",
        description = "Authentication REST APIs in M2E Single Sign On to LOGIN, RESET PASSWORD etc.."
)
@RestController
@RequestMapping("/v1")
@Slf4j
public class AuthenticationController {

    @Autowired
    AuthenticationService authenticationService;

    @Operation(
            summary = "Login to M2E Single Sign On  REST API",
            description = "Login to M2E Single Sign On Platform"
    )
    @PostMapping("/login")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    content = @Content(mediaType = "application/json", schema = @Schema(oneOf = {LoginResponseDto.class, RedirectLoginRespDto.class})))
    })
    public ResponseEntity<ApiResponse<?>> login(
            @Valid @RequestBody LoginRequestDto loginRequest,
            HttpServletRequest httpServletRequest
    ) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(authenticationService.login(loginRequest, httpServletRequest));
    }

    @Operation(
            summary = "Login to M2E Single Sign On  REST API",
            description = "Login to M2E Single Sign On Platform"
    )
    @PostMapping("/login-with-question")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    content = @Content(mediaType = "application/json", schema = @Schema(oneOf = {LoginResponseDto.class, RedirectLoginRespDto.class})))
    })
    public ResponseEntity<ApiResponse<?>> loginWithSecretQuestion(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth,
            @Valid @RequestBody SecretQuestionDto secretQuestion,
            HttpServletRequest httpServletRequest
    ) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(authenticationService.loginWithSecretQuestion(auth, secretQuestion, httpServletRequest));
    }

    @Operation(
            summary = "Change Password to M2E Single Sign On  REST API",
            description = "Change Password to M2E Single Sign On Platform"
    )
    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<?>> changePassword(@RequestHeader(HttpHeaders.AUTHORIZATION) String auth, @Valid @RequestBody ChangePasswordRequest changePasswordRequest, HttpServletRequest httpServletRequest) {
        return ResponseEntity.status(HttpStatus.OK).body(authenticationService.changePassword(auth, changePasswordRequest, httpServletRequest));
    }

    @Operation(
            summary = "Activate User to M2E Single Sign On  REST API",
            description = "Activate User to M2E Single Sign On Platform"
    )
    @PostMapping("/activate-user")
    public ResponseEntity<ApiResponse<?>> activateUser(@RequestHeader(HttpHeaders.AUTHORIZATION) String auth, @Valid @RequestBody ActivateUserReqDto activateUserRequest, HttpServletRequest httpServletRequest) {
        return ResponseEntity.status(HttpStatus.OK).body(authenticationService.activateUser(auth, activateUserRequest, httpServletRequest));

    }

    @Operation(
            summary = "Validate Hardtoken Searial to M2E Single Sign On  REST API",
            description = "Validate Hardtoken Searial to M2E Single Sign On Platform"
    )
    @PostMapping("/valHardtokenSerialNo")
    public ResponseEntity<ApiResponse<?>> validateSerialNo(@RequestHeader(HttpHeaders.AUTHORIZATION) String auth, @Valid @RequestBody ValidateHardtokenSerialReqDto validateSerialnoRequest, HttpServletRequest httpServletRequest) {
        return ResponseEntity.status(HttpStatus.OK).body(authenticationService.validateHardtokenSerial(auth, validateSerialnoRequest, httpServletRequest));
    }

    @Operation(
            summary = "Validate Hardtoken otp  to M2E Single Sign On  REST API",
            description = "Validate Hardtoken otp to M2E Single Sign On Platform"
    )
    @PostMapping("/valHardtokenOtp")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    content = @Content(mediaType = "application/json", schema = @Schema(oneOf = {ValidateHardTokenRes.class, ValidateHardTokenRedirectRes.class})))
    })
    public ResponseEntity<ApiResponse<?>> validateHardtokenOtp(@RequestHeader(HttpHeaders.AUTHORIZATION) String auth, @Valid @RequestBody VerifyHardtokenOtpReqDto verifyHardtokenOtpReq, HttpServletRequest httpServletRequest) {
        return ResponseEntity.status(HttpStatus.OK).body(authenticationService.validateHardtokenOtp(auth, verifyHardtokenOtpReq, httpServletRequest));
    }

    @Operation(
            summary = "Logout  to M2E Single Sign On  REST API",
            description = "Logout to M2E Single Sign On Platform"
    )
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<?>> logout(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String auth,
            HttpServletRequest httpServletRequest) {
        return ResponseEntity.status(HttpStatus.OK).body(authenticationService.logout(auth, httpServletRequest));
    }

    @Operation(
            summary = "Check Forgot Password User to M2E Single Sign On REST API",
            description = "Check user profile and token indicator for forgot password"
    )
    @PostMapping("/forgotpassword/check")
    public ResponseEntity<ApiResponse<?>> checkForgotPasswordUser(@Valid @RequestBody ForgotPasswordReqDto forgotPasswordRequest, HttpServletRequest httpServletRequest) {
        return ResponseEntity.status(HttpStatus.OK).body(authenticationService.checkForgotPasswordUser(forgotPasswordRequest, httpServletRequest));
    }

    @Operation(
            summary = "Forgot password  to M2E Single Sign On  REST API",
            description = "Forgot password to get temporary password M2E Single Sign On Platform"
    )
    @PostMapping("/forgotpassword")
    public ResponseEntity<ApiResponse<?>> forgotpassword(@Valid @RequestBody ForgotPasswordReqDto forgotPasswordRequest, HttpServletRequest httpServletRequest) {
        return ResponseEntity.status(HttpStatus.OK).body(authenticationService.forgotPassword(forgotPasswordRequest, httpServletRequest));
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<RefreshTokenResp>> refreshToken(@RequestHeader(HttpHeaders.AUTHORIZATION) String auth,
                                                                      @Valid @RequestBody RefreshTokenReq refreshTokenReq,
                                                                      HttpServletRequest httpServletRequest) {
        return ResponseEntity.status(HttpStatus.OK).body(authenticationService.refreshToken(auth, refreshTokenReq, httpServletRequest));
    }

    @Operation(
            summary = "Regenerate Access Token",
            description = "Regenerate access token when switch the company")
    @PostMapping("/regenerate-access-token")
    public ResponseEntity<ApiResponse<RegenerateTokenResp>> regenerateAccessToken(@RequestHeader(HttpHeaders.AUTHORIZATION) String auth, @RequestBody RegenerateTokenReq request, HttpServletRequest httpServletRequest) {
        return ResponseEntity.status(HttpStatus.OK).body(authenticationService.regenerateAccessToken(auth, request, httpServletRequest));
    }

    @Operation(
            summary = "Generate Mobile Token",
            description = "Generate Mobile Token")
    @PostMapping("/generate-mobile-token")
    public ResponseEntity<ApiResponse<GenerateMobileTokenResp>> generateMobileToken(@RequestBody GenerateMobileTokenReq request) {
        return ResponseEntity.status(HttpStatus.OK).body(authenticationService.generateMobileToken(request));
    }

    @Operation(
            summary = "Update Reset Password Date",
            description = "This endpoint is for mobile to notify web about password change. Web database is the source of truth for password change.")
    @PostMapping("/update-reset-password-date")
    public ResponseEntity<ApiResponse<Void>> updateResetPasswordDate(@RequestBody UserIdRequest request) {
        // For internal (mobile BE) use
        // No auth token because forgot password (pre-login change password) also needs to call this
        return ResponseEntity.ok(authenticationService.updateResetPasswordDate(request));
    }

    @Operation(
            summary = "Build Login Construct Response",
            description = "Build Login Construct Response for SSOExternalLogin")
    @PostMapping("/construct-login-response")
    public ResponseEntity<ApiResponse<?>> constructLoginResponse(@RequestHeader(HttpHeaders.AUTHORIZATION) String auth, HttpServletRequest httpServletRequest) {
        return ResponseEntity.ok(authenticationService.externalConstructLoginResponse(auth, httpServletRequest));
    }
}