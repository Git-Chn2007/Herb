package io.chn.herb.auth.common;

import io.chn.herb.common.StatusCode;
import lombok.Getter;

/**
* 发送验证码lua脚本映射
* */
@Getter
public enum SmsSendResult {

    SUCCESS(1,StatusCode.SUCCESS, "发送成功"),
    COOLING(-2, StatusCode.SMS_SEND_TOO_FREQUENT, "60 秒内只能发送一次"),
    IP_BLOCKED(-3, StatusCode.SMS_IP_BLOCKED, "当前网络已被限制"),
    IP_LIMIT(-4, StatusCode.SMS_SEND_TOO_FREQUENT, "请求过于频繁"),
    PHONE_HOUR_LIMIT(-5, StatusCode.SMS_SEND_TOO_FREQUENT, "该手机号本小时发送次数已达上限"),
    PHONE_DAY_LIMIT(-6, StatusCode.SMS_SEND_TOO_FREQUENT, "该手机号今日发送次数已达上限"),
    PHONE_BLOCKED(-7, StatusCode.SMS_SEND_TOO_FREQUENT, "该手机号已被限制");



    private final long code;
    private final StatusCode statusCode;
    private final String message;

    SmsSendResult(long code, StatusCode statusCode, String message) {
        this.code = code;
        this.statusCode = statusCode;
        this.message = message;
    }

    public static SmsSendResult from(Long code) {
        if (code == null) {
            return IP_BLOCKED;
        }
        for (SmsSendResult value : SmsSendResult.values()) {
            if (value.code == code) {
                return value;
            }
        }
        return IP_LIMIT;
    }
}
