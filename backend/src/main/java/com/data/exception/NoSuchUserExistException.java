package com.data.exception;

public class NoSuchUserExistException extends RuntimeException {

    public NoSuchUserExistException(String message) {
        super(message);
    }
}
