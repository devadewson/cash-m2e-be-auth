package com.m2e.authetication.consts;

import lombok.Getter;

import java.util.Arrays;

@Getter
public enum RCASLoginProvider {
    INDONESIA("INDONESIA", "ID"),
    MALAYSIA("MALAYSIA", "MY"),
    SINGAPORE("SINGAPORE", "SG"),
    PHILIPPINES("PHILIPPINES", "PH"),
    VIETNAM("VIETNAM", "VN"),
    CAMBODIA("CAMBODIA", "KH"),
    HONGKONG("HONGKONG", "HK"),
    HONG_KONG("HONG KONG", "HK"),
    SHANGHAI("SHANGHAI", "CN"),
    BEIJING("BEIJING", "CN");

    final String rcasProvider;
    final String provider;

    RCASLoginProvider(String rcasProvider, String provider) {
        this.rcasProvider = rcasProvider;
        this.provider = provider;
    }

    public static RCASLoginProvider fromName(String name) {
        if (name == null) {
            return INDONESIA;
        }
        return Arrays.stream(values())
                .filter(providerName -> providerName.getRcasProvider().equalsIgnoreCase(name))
                .findFirst()
                .orElse(INDONESIA);
    }
}
