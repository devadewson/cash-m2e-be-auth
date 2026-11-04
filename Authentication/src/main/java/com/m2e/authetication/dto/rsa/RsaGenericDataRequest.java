package com.m2e.authetication.dto.rsa;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class RsaGenericDataRequest {
    @Schema(description = "Extra data needed for RSA")
    private RsaGenericExtraData rsaExtraData;

    private String secretQId;
    private String secretQAnswer;
}
