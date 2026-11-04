package com.m2e.authetication.dto.rsa;

import com.m2e.authetication.consts.ActionType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Schema(name = "Validate secret question and answer to gain access to RSA-secured endpoints")
public class ValidateSecretQuestionRequestDto {
    @NotBlank(message = "secretQAnswer cannot be blank")
    private String secretQAnswer;

    @NotBlank(message = "secretQId cannot be blank")
    private String secretQId;

    @Schema(
            description =
                    "List of rsaTransactionIds from /rsa-analyze (typically one only, can be more if batch e.g., task approval)")
    private List<String> rsaTransactionIds = List.of();

    @Schema
    private RsaGenericExtraData rsaExtraData;

    @Deprecated(since = "0.0.1-SNAPSHOT")
    @Schema(description = "To be replaced by rsaTransactionIds")
    private ActionType actionType;
}
