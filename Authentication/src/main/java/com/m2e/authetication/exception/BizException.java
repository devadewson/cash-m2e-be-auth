package com.m2e.authetication.exception;
public class BizException extends  RuntimeException{
    public BizException(String responseCode){
        super(responseCode);
    }
}
