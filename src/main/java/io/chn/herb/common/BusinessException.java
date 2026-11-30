package io.chn.herb.common;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException{
    private int code;

    public BusinessException(StatusCode statusCode) {
        super(statusCode.getMessage());
        this.code = statusCode.getCode();
    }

    public BusinessException(StatusCode statusCode, String detailMessage) {
        super(detailMessage);
        this.code = statusCode.getCode();
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
