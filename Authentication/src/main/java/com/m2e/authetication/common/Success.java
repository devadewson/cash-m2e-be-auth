package com.m2e.authetication.common;

public final class Success<D> implements Result<D, Exception> {
    private final D value;
    public Success(D value) {
        this.value = value;
    }
    @Override
    public D getData() {
        return value;
    }

    public boolean isAnError() {
        return false;
    }
}
