package com.m2e.authetication.consts;

import lombok.Getter;

@Getter
public enum MenuCode {

    USER_ADMINISTRATION("User Administration"),
    MAINTENANCE_REQUEST("Maintenance Request"),
    HELP("Help"),
    NOTIFICATION("Notification"),
    PROFILE("Profile"),
    LOGOUT("Logout"),
    COMPANY_NAME("Company Name");

    final String value;
    MenuCode(String value) {
        this.value = value;
    }
}
