package com.m2e.authetication.dto.integration.cashlite.acctproduct.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SnakeCaseCashliteProductAcctReq {
    @JsonProperty("application_id")
    private String applicationId;
    @JsonProperty("user_id")
    private String userId;
    @JsonProperty("company_id")
    private String companyId;
}