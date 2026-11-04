package com.m2e.authetication.consts;

import lombok.Getter;

@Getter
public enum DowntimeCategory {
    GLOBAL("GLOBAL"),
    PROVIDER("PROVIDER");

    final String value;
    DowntimeCategory(String value) {
        this.value = value;
    }
}

