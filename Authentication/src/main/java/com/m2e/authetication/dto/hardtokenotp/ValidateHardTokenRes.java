package com.m2e.authetication.dto.hardtokenotp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ValidateHardTokenRes {
	private String isRedirectStatus;
	private String accessToken;
	private String verifyToken;
}
