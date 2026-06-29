package com.litao.exception;

import com.litao.constant.HttpStatus;

/**
 * 账号异常（默认404）
 */
public class AccountNotFoundException extends BaseException {

    public AccountNotFoundException() {
        super(HttpStatus.NOT_FOUND, "账号异常");
    }

    public AccountNotFoundException(String msg) {
        super(HttpStatus.NOT_FOUND, msg);
    }

    public AccountNotFoundException(int code, String msg) {
        super(code, msg);
    }
}
