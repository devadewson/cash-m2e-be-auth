package com.m2e.authetication.dto.login;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Schema(description = "Validate security question answer if challenge flow is triggered by RSA")
public class SecretQuestionDto implements Serializable {
    @NotBlank
    @Schema(description = "Secret question ID")
    private String secretQId;

    @NotBlank
    @Schema(description = "Secret question answer")
    private String secretQAnswer;

    @Schema(description = "rsaTransactionId from /v1/rsa-analyze (when sending to /v1/validate-secretQuestion) "
            + "or /v1/login (when sending to /v1/login-with-question)")
    private String rsaTransactionId;
}
