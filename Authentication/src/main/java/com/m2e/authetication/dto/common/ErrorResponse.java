package com.m2e.authetication.dto.common;

import com.m2e.authetication.consts.BizErrorCode;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ErrorResponse {
    private String responseCode="0000";

    public ErrorResponse(BizErrorCode errorCode) {
        responseCode = errorCode.getValue();
    }
}
