package com.exam.common.exception;

import lombok.Getter;

@Getter
public class BaseException extends RuntimeException {
    private final Integer code;

    public BaseException(String message) {
        super(message);
        this.code = 500;
    }

    public BaseException(Integer code, String message) {
        super(message);
        this.code = code;
    }
}
