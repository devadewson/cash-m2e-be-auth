package com.m2e.authetication.service;

import com.m2e.authetication.common.Failed;
import com.m2e.authetication.common.Result;
import com.m2e.authetication.common.Success;
import com.m2e.authetication.consts.Code200ResultType;
import com.m2e.authetication.consts.RcasLoginStatusCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

@Slf4j
public class Code200Processor {

    public static Result<String, Exception> of(final String responseCode, final String passwordAgeRemaining) {

        log.info("[Code200Processor][START] responseCode={}, passwordAgeRemaining={}", responseCode, passwordAgeRemaining);

        if (RcasLoginStatusCode.RESET_PASSWORD.getCode().equals(responseCode)) {
            log.info("[Code200Processor] RESET_PASSWORD flow detected");

            int remaining;
            try {
                remaining = Integer.parseInt(passwordAgeRemaining);
                log.debug("[Code200Processor] Parsed passwordAgeRemaining={}", remaining);
            } catch (NumberFormatException ex) {
                log.error("[Code200Processor][ERROR] Invalid passwordAgeRemaining value: {}", passwordAgeRemaining, ex);
                return new Failed(ex);
            }

            if (remaining <= 0) {
                log.warn("[Code200Processor] Password is expired (remaining={})", remaining);
                return new Success(Code200ResultType.PASSWORD_IS_EXPIRED.getCode(StringUtils.EMPTY)
                );
            } else {
                log.warn("[Code200Processor] Password reset required (remaining={})", remaining);
                return new Success(Code200ResultType.RESET_PASSWORD_REQUIRED.getCode(StringUtils.EMPTY)
                );
            }
        }

        log.info("[Code200Processor] No special handling required, delegating to default handler");
        return getDefaultResult(responseCode);
    }

    public static Result<String, Exception> getDefaultResult(final String responseCode) {
        String rspCode = (responseCode == null) ? StringUtils.EMPTY : responseCode;
        log.debug("[Code200Processor][DEFAULT] responseCode={}", rspCode);
        return new Success(Code200ResultType.DEFAULT.getCode(rspCode));
    }
}
