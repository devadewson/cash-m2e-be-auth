package com.m2e.authetication.dto.login;

import com.m2e.authetication.dto.common.PayloadDetReq;
import lombok.Data;

import java.io.Serializable;

@Data
public class RedirectResponseDto implements Serializable {
    private String redirectURL;
    private PayloadDetReq redirectPayload;
}
