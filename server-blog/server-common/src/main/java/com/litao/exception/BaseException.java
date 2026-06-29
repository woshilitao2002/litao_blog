package com.litao.exception;

import com.litao.constant.HttpStatus;

public class BaseException extends RuntimeException{
    private int code = HttpStatus.ERROR;

    public BaseException() {
    }

    public BaseException(String message) {
        super(message);
    }

    public BaseException(int code, String message) {

        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
