package io.chn.herb.auth.common;

import io.chn.herb.common.StatusCode;
import lombok.Getter;

@Getter
public enum SmsLoginResult {

    SUCCESS(1, StatusCode.SUCCESS, "验证通过"),
    CODE_EXPIRED(-2, StatusCode.SMS_CODE_EXPIRED, "验证码已失效，请重新获取"),
    IP_BLOCKED(-3, StatusCode.SMS_IP_BLOCKED, "当前网络已被限制"),
    IP_LIMIT(-4, StatusCode.TOO_MANY_REQUESTS, "请求过于频繁"),
    CODE_ERROR(-5, StatusCode.SMS_CODE_ERROR, "验证码不正确"),
    ERROR_LIMIT(-6, StatusCode.SMS_CODE_ERROR, "错误次数过多，验证码已作废");

    private final long code;
    private final StatusCode statusCode;
    private final String message;

    SmsLoginResult(long code, StatusCode statusCode, String message) {
        this.code = code;
        this.statusCode = statusCode;
        this.message = message;
    }

    public static SmsLoginResult from(Long code) {

        if (code == null) {
            return SmsLoginResult.CODE_ERROR;
        }

        if (StatusCode.SUCCESS.getCode() == code) {
            return SmsLoginResult.SUCCESS;
        }

        return SmsLoginResult.CODE_ERROR;
    }
}
