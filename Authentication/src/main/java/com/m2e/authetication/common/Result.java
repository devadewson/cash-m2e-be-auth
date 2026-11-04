package com.m2e.authetication.common;

public sealed interface Result<T,D> permits Success, Failed{

    T getData();

    boolean isAnError();
}
