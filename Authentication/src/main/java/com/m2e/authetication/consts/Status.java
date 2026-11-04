package com.m2e.authetication.consts;

import lombok.Getter;

@Getter
public enum Status {

    UNDELETED(false),
    DELETED(true);

    final boolean code;

    Status(boolean code) {
        this.code = code;
    }

}
