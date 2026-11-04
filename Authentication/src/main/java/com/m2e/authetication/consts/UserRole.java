package com.m2e.authetication.consts;


import lombok.Getter;

@Getter
public enum UserRole {

    ADMIN(1,"ADMIN", "Admin"),
    CHECKER(2,"CHECKER","Checker"),
    MAKER(3,"MAKER","Maker"),
    USER(4, "USER", "User");

    final String value;
    final Integer rank;
    final String description;

    UserRole(Integer rank,String value, String description) {
        this.value = value;
        this.rank = rank;
        this.description = description;
    }

    public static UserRole fromCode(String code) {
        for (UserRole role : UserRole.values()) {
            if (role.getValue().equalsIgnoreCase(code)) {
                return role;
            }
        }

        throw new IllegalArgumentException("No enum constant with code " + code);
    }
}
