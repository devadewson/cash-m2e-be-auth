package com.m2e.authetication.dto.integration.cashlite.acctproduct.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CashliteProductAcctRes implements Serializable {
    @JsonProperty("status_code")
    private String statusCode;
    @JsonProperty("status_dscp")
    private String statusDescription;
    private CashliteProductAcctDataRes data;
}