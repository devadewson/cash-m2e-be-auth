package com.m2e.authetication.dto.rsa;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Schema(name = "RSA Generic Extra Data")
public class RsaGenericExtraData {
    @Schema(
            description =
                    "Corp ID of the intended action. If actionType is SWITCH_CORP, send this value. If empty, defaults to the current corp ID.")
    private String corpId;

    private String devicePrint;
    private String geoLocation;
    private String deviceTokenCookie;
}
