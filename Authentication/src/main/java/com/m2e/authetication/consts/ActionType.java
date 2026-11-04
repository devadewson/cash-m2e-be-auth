package com.m2e.authetication.consts;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Used in RSA Analyze endpoints.
 * - {@link com.m2e.authetication.controller.RsaController#preemptiveAnalyze}
 *
 * This enum is mostly, but not strictly a subset of {@link com.m2e.rsa.dto.enums.TransactionType}.
 */
@Getter
@RequiredArgsConstructor
public enum ActionType {
    SWITCH_CORP("User switches corp."),
    CHANGE_PASSWORD("User changes password."),
    MAKER_REQUEST("Maker request."),

    /**
     * Not to be used in request body directly.
     * Already has dedicated RSA Analyze handling via {@link com.m2e.authetication.controller.AuthenticationController#login}
     */
    @Schema(hidden = true)
    LOGIN("User logs in.");

    private final String eventDescription;
}
