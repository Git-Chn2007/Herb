package io.chn.herb.mq.core;

import lombok.Getter;

import java.util.EnumMap;

/*消息业务类型
   写进消息头x-bit-type
   失败重发据此还原消息类型
   监控指标
 */
@Getter
public enum MqBizType {
    ORDER_CREATED("订单创建"),
    ORDER_PAID("订单支付成功"),
    ORDER_CANCEL("订单取消"),
    ORDER_DELAY("订单超时延迟"),
    SECKILL_ORDER("秒杀下单"),
    HERB_CHANGED("药材变更同步ES");

    private final String desc;

    MqBizType(String desc) {
        this.desc = desc;
    }
}
