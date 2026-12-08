package io.chn.herb.common;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException{
    private int code;

    // 复用StatusCode
    public BusinessException(StatusCode statusCode) {
        super(statusCode.getMessage());
        this.code = statusCode.getCode();
    }

    // 根据业务传入具体msg
    public BusinessException(StatusCode statusCode, String detailMessage) {
        super(detailMessage);
        this.code = statusCode.getCode();
    }

    // 自定义code和msg
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
