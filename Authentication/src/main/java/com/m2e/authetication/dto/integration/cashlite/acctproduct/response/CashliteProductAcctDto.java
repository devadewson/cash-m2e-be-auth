package com.m2e.authetication.dto.integration.cashlite.acctproduct.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CashliteProductAcctDto {
    String productDesc;
    String productName; // product code returned from third party
    List<CashliteProductAcctDetail> acctList;
}
