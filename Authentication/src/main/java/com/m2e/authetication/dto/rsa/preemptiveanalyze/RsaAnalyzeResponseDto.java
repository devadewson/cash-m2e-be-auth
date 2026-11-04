package com.m2e.authetication.dto.rsa.preemptiveanalyze;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(name = "Preemptive RSA Analyze response before secured endpoints such as Change Password")
public class RsaAnalyzeResponseDto {
    private String deviceTokenCookie;
    private String rsaTransactionId;
}
