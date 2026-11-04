package com.m2e.authetication.dto.rsa;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ChallengeIdDto {
    @Schema(description = "Challenge ID from /validate-secretQuestion if security question challenge flow is triggered by RSA")
    private String challengeId;
}
