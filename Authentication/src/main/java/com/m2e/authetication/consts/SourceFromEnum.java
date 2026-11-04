package com.m2e.authetication.consts;

import lombok.Getter;

@Getter
public enum SourceFromEnum {
	RCMS_MOBILE("RCMS-MOBILE"),
	RCMS_WEB("RCMS-WEB"),
	CONV_MOBILE("CONV-MOBILE"),
	CONV_WEB("CONV-WEB");

    private final String description;

    SourceFromEnum(String description) {
        this.description = description;
    }

}
