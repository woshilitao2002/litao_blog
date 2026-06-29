package com.litao.exception;

import com.litao.constant.HttpStatus;

/**
 * 密码错误异常
 */
public class PasswordErrorException extends BaseException{
    public PasswordErrorException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }

    public PasswordErrorException() {
        super(HttpStatus.BAD_REQUEST, "密码错误");
    }
}
