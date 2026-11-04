package com.m2e.authetication.dto.refreshtoken;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RefreshTokenReq {
    @NotNull(message = "refreshToken cannot be empty") @NotBlank(message = "refreshToken cannot be blank")
    private String refreshToken;
    private String currCorpId;

    public String getCurrCorpId(final CharSequence fallBackValue) {
        if (fallBackValue == null || fallBackValue.isEmpty()) throw new UnsupportedOperationException("The Default Value of Corp ID in Refresh Token payload cannot be Null");
        if (this.currCorpId == null || this.currCorpId.isEmpty()) return fallBackValue.toString();
        return currCorpId;
    }
}
