package io.chn.herb.common;

import lombok.Getter;

@Getter
public enum StatusCode {
    SUCCESS(200, "Success"),
    // ================= 通用 =================
    PARAM_ERROR(40000, "参数不合法"),
    UNAUTHORIZED(40100, "未登录或登录已失效"),
    TOKEN_INVALID(40101, "登录凭证无效，请重新登录"),
    TOKEN_EXPIRED(40102, "登录已过期，请重新登录"),
    FORBIDDEN(40300, "没有操作权限"),
    NOT_FOUND(40400, "资源不存在"),
    TOO_MANY_REQUESTS(42900, "操作过于频繁，请稍后再试"),
    SYSTEM_ERROR(50000, "系统繁忙，请稍后重试"),

    // ================= 账号 1xxxx =================
    USER_NOT_FOUND(10001, "账号不存在"),
    PASSWORD_ERROR(10002, "用户名或密码错误"),
    ACCOUNT_DISABLED(10003, "账号已被禁用"),
    USERNAME_EXISTS(10004, "用户名已被占用"),
    PHONE_EXISTS(10005, "手机号已注册"),
    SMS_CODE_ERROR(10100, "验证码不正确"),
    SMS_CODE_EXPIRED(10101, "验证码已失效，请重新获取"),
    SMS_SEND_TOO_FREQUENT(10102, "验证码发送过于频繁"),
    SMS_IP_BLOCKED(10103, "当前网络环境异常，请稍后再试"),
    SMS_SEND_FAILED(10104, "验证码发送失败"),
    SIGN_ALREADY(10105, "今天已经签到过了"),

    // ================= 商品 2xxxx =================
    HERB_NOT_FOUND(20001, "药材不存在或已下架"),
    STOCK_NOT_ENOUGH(20002, "库存不足"),
    HERB_OFF_SHELF(20003, "该药材已下架"),

    // ================= 订单 3xxxx =================
    ORDER_NOT_FOUND(30001, "订单不存在"),
    ORDER_STATUS_ILLEGAL(30002, "当前订单状态不允许该操作"),
    ORDER_ALREADY_PAID(30003, "订单已支付，请勿重复支付"),
    ORDER_AMOUNT_ERROR(30004, "订单金额校验失败"),
    ORDER_OWNER_MISMATCH(30005, "无权操作他人订单"),

    // ================= 营销 4xxxx =================
    SECKILL_NOT_START(40001, "活动尚未开始"),
    SECKILL_ENDED(40002, "活动已结束"),
    SECKILL_SOLD_OUT(40003, "手慢了，已被抢光"),
    SECKILL_REPEAT(40004, "每个账号限参与一次"),

    // ================= 基础设施 5xxxx =================
    MQ_SEND_FAILED(50001, "消息发送失败，请稍后重试"),
    SEARCH_UNAVAILABLE(50002, "搜索服务暂不可用");

    private final int code;
    private final String message;

    StatusCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
