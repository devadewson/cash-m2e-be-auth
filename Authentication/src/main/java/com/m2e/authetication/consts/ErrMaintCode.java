package com.m2e.authetication.consts;

import lombok.Getter;

@Getter
public enum ErrMaintCode {
    LT01("Login Success"),
    LT02("Wrong password"),
    LT03("Exceeded maximum login attempts"),
    LT04("No user found"),
    LT05("User is inactive"),
    LT06("User is dormant"),
    LT07("Wrong OTP Pin"),
    LT10("Session is timeout"),
    LT12("Force change password success"),
    LT15("User is being locked"),
    LT18("Password is expired"),
    LT21("Password does not comply"),
    LT24("Registration not completed"),
    LT25("System downtime"),
    LT26("OTP pin has exceeded the retry limit"),
    LT27("Corporate is terminated"),
    LT28("Self-change password success"),
    LT31("Internal CAS error"),
    LT33("Switch corporate"),
    LT34("System force logout – User linkage"),
    LT35("Virtual user ID not allowed to login."),
    LT36("User is deactivated/kill switch activated");


    final String desc;

    ErrMaintCode(String desc) {
        this.desc = desc;
    }
}
