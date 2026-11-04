package com.m2e.authetication.dto.forgotpassword;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ForgotPasswordReqDto {
    @NotNull(message = "companyId cannot be empty")
    @NotBlank(message = "companyId cannot be blank")
    private String companyId;

    @NotNull(message = "userId cannot be empty")
    @NotBlank(message = "userId cannot be blank")
    private String userId;

    @NotNull(message = "emailAddress cannot be empty")
    @NotBlank(message = "emailAddress cannot be blank")
    @Email(message = "emailAddress format is invalid")
    private String emailAddress;

    private String hardTokenOtp;
}
