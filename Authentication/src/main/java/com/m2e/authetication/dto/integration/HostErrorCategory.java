package com.m2e.authetication.dto.integration;

import lombok.Getter;

@Getter
public enum HostErrorCategory {
    COMMON("Common"),
    CUOB("Corporate and User On Boarding"),
    USRTSK("User Tasklist"),
    QACSLST("Quick Access Customization list"),
    SCHEDTRX("Schedule Transaction Error List");

    private final String description;

    HostErrorCategory(String description) {
        this.description = description;
    }
}
