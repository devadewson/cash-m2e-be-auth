package com.m2e.authetication.dto.changepassword;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChangePasswordRequest {
    @NotNull(message = "nonce cannot be empty")
    @NotBlank(message = "nonce cannot be blank")
    private String nonce;

    @NotNull(message = "new password cannot be empty")
    @NotBlank(message = "new password cannot be blank")
    private String newPassword;

    @NotNull(message = "old password cannot be empty")
    @NotBlank(message = "old password cannot be blank")
    private String oldPassword;

    @NotNull(message = "newLen cannot be empty")
    @NotBlank(message = "newLen cannot be blank")
    private String newLen;

    @NotNull(message = "oldLen cannot be empty")
    @NotBlank(message = "oldLen cannot be blank")
    private String oldLen;

    private boolean isSelfChangePwd;

    @JsonProperty("isPreLogin")
    @Schema(description = "Indicates pre-login reset password or post-login change password")
    private boolean isPreLogin;

    @Schema(description = "rsaTransactionId from /v1/rsa-analyze, required if isPreLogin is true")
    private String rsaTransactionId;
}
