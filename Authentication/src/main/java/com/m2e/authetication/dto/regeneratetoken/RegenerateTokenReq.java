package com.m2e.authetication.dto.regeneratetoken;

import com.m2e.authetication.dto.rsa.RsaExtraDataAware;
import com.m2e.authetication.dto.rsa.RsaGenericExtraData;
import com.m2e.authetication.dto.rsa.RsaTransactionIdAware;
import lombok.Data;

@Data
public class RegenerateTokenReq implements RsaExtraDataAware, RsaTransactionIdAware {
    private String corpId;
    private String refreshToken;
    private String rsaTransactionId;
    private RsaGenericExtraData rsaExtraData;
}
