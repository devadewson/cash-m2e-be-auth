package com.m2e.authetication.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

public class RcasException extends RuntimeException{
    public RcasException(String message) {
        super(message);
    }
}
