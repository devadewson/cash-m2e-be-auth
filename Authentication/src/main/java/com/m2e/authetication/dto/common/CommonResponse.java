package com.m2e.authetication.dto.common;

import lombok.*;

@Data
public class CommonResponse {
    private String responseCode;

    public static final CommonResponse DEFAULT_INSTANCE = new CommonResponse();
}
