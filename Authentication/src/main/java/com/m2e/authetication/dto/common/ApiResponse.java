package com.m2e.authetication.dto.common;

import com.m2e.authetication.consts.BizErrorCode;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ApiResponse<E> {
    private ErrorResponse msgHeader;
    private E msgBody;

    public ApiResponse(BizErrorCode errorCode) {
        this.msgHeader = new ErrorResponse(errorCode);
    }

    public ApiResponse(BizErrorCode errorCode, E msgBody) {
        this.msgHeader = new ErrorResponse(errorCode);
        this.msgBody = msgBody;
    }
}
