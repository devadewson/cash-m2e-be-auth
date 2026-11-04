package com.m2e.authetication.dto.rsa.preemptiveanalyze;

import com.m2e.authetication.consts.ActionType;
import com.m2e.authetication.dto.rsa.RsaGenericExtraData;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Data
@Schema(name = "Preemptive RSA Analyze request before secured endpoints such as Change Password")
public class RsaAnalyzeRequestDto {

    @Schema(description = "Type of action to analyze for")
    @NotNull(message = "actionType cannot be empty")
    private ActionType actionType;

    @Schema(description = "Extra data needed for RSA")
    @NotNull(message = "rsaExtraData cannot be empty")
    private RsaGenericExtraData rsaExtraData;
}
