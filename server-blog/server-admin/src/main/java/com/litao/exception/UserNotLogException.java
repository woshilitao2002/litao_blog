package com.litao.exception;

public class UserNotLogException extends BaseException{
    public UserNotLogException(String message) {
        super(message);
    }

    public UserNotLogException() {
        super();
    }
}
