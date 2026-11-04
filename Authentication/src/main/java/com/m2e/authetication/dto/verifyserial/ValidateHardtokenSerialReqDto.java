package com.m2e.authetication.dto.verifyserial;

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
public class ValidateHardtokenSerialReqDto {
	@NotNull(message = "companyId cannot be empty") @NotBlank(message = "companyId cannot be blank")
	private String companyId;
	@NotNull(message = "tokenSerialNo cannot be empty") @NotBlank(message = "tokenSerialNo cannot be blank")
	private String tokenSerialNo;
}
