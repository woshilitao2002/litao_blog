package com.litao.exception;

public class UsernameIsExistException extends BaseException{
    public UsernameIsExistException(String message) {
        super(message);
    }

    public UsernameIsExistException() {
        super();
    }
}
