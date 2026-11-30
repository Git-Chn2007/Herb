package io.chn.herb.common;

import lombok.Data;

@Data
public class Result<T> {
    private int code;
    private String message;
    private T data;

    public Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    // 成功统一响应返回（无data）
    public static<T> Result<T> success() {
        return new Result<>(StatusCode.SUCCESS.getCode(), "success", null);
    }

    // 成功统一返回响应（有data）
    public static<T> Result<T> success(T data) {
        return new Result<>(StatusCode.SUCCESS.getCode(), "success", data);
    }

    // 错误统一响应返回
    public static<T> Result<T> error(StatusCode statusCode) {
        return new Result<>(statusCode.getCode(), statusCode.getMessage(), null);
    }

    public static<T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null);
    }

    public boolean isSuccess() {
        return code == StatusCode.SUCCESS.getCode();
    }
}
