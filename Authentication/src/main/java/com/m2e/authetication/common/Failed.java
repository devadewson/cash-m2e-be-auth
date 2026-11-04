package com.m2e.authetication.common;

public final class Failed implements Result<String, Exception> {
    private final Exception ex;
    public Failed(final Exception ex) {
        this.ex = ex;
    }
    @Override
    public String getData() {
        if (this.ex == null) return "Exception is null";
        return ex.getMessage();
    }

    public boolean isAnError() {
        return true;
    }
}
