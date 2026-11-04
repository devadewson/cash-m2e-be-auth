package com.m2e.authetication.dto.integration.cashlite.acctproduct.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CashliteProductAcctDetail {
    String acctno;
    String acctTypeDesc;
    String acctTypeCode;
    String currencyCode;
}
