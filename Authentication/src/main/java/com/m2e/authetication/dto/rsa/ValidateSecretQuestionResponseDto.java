package com.m2e.authetication.dto.rsa;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@Schema(name = "Validate secret question and answer to gain access to RSA-secured endpoints")
public class ValidateSecretQuestionResponseDto {
    private boolean max;
    private boolean validAnswer;
    private int attemptNumber;

    @Deprecated(since = "0.0.1-SNAPSHOT")
    @Schema(
            description =
                    "To be replaced by checking transactionIds when sent to /validate-secretQuestion and RSA-secured endpoints")
    private String challengeId;
}
