package com.m2e.authetication.consts;

import lombok.Getter;

@Getter
public enum JWTokenRole {
    USER,
    TEMP,
    PRE_2FA;
}
