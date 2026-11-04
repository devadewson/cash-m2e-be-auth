package com.m2e.authetication.consts;

import lombok.Getter;

@Getter
public enum ApplicationCode {

    RCMS("200"),
    CASHLITE("202"),
    PORTFOLIO("203");

    final String code;
    ApplicationCode(String code){
        this.code = code;
    }
}
