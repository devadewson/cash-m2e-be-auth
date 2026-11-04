package com.m2e.authetication.dto.hardtokenotp;

import com.fasterxml.jackson.annotation.JsonProperty;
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
public class VerifyHardtokenOtpReqDto {
	@NotNull(message = "token cannot be empty") @NotBlank(message = "token cannot be blank")
	private String token;

	private String refreshToken;

	@JsonProperty("isLogin")
	private boolean isLogin;
}
