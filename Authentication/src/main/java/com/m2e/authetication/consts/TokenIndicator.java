package com.m2e.authetication.consts;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TokenIndicator {
    NEW_USER("0"),
    SOFT_TOKEN("1"),
    HARD_TOKEN("2");

    private final String value;

    public static TokenIndicator fromValue(String value) {
        for (TokenIndicator indicator : values()) {
            if (indicator.value.equals(value)) {
                return indicator;
            }
        }
        throw new IllegalArgumentException("Unknown TokenIndicator value: " + value);
    }
}
