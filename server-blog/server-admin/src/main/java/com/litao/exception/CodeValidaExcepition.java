package com.litao.exception;

import com.litao.constant.HttpStatus;

/**
 * 验证码错误异常
 */
public class CodeValidaExcepition extends BaseException{
    public CodeValidaExcepition() {
        super(HttpStatus.BAD_REQUEST, "验证码错误");
    }

    public CodeValidaExcepition(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
