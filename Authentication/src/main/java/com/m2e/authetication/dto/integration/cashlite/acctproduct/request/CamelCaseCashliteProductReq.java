package com.m2e.authetication.dto.integration.cashlite.acctproduct.request;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CamelCaseCashliteProductReq {
    private String applicationId;
    private String userId;
    private String companyId;
}