package io.chn.herb.mq.core;

import lombok.Data;
import org.springframework.amqp.rabbit.connection.CorrelationData;

/*
* 自定义业务相关的Correlation
* */
@Data
public class MqCorrelationData extends CorrelationData {

    private final String messageId;
    private final String bizType;
    private final String bizKey;
    private final String traceId;
    private final String exchange;
    private final String routingKey;
    private final boolean isRetry;
    private final String bodyJson;

    public MqCorrelationData(String messageId, String bizType, String bizKey, String traceId, String exchange, String routingKey, boolean isRetry, String bodyJson) {
        super(messageId);
        this.messageId = messageId;
        this.bizType = bizType;
        this.bizKey = bizKey;
        this.traceId = traceId;
        this.exchange = exchange;
        this.routingKey = routingKey;
        this.isRetry = isRetry;
        this.bodyJson = bodyJson;
    }

    // 普通发送场景构建correlationData
    public static MqCorrelationData of(BaseMessage message, String exchange, String routingKey, String bodyJson) {
        return new MqCorrelationData(message.getMessageId(), message.getBizType(), message.getBizKey(), message.getTraceId(), exchange, routingKey, false, bodyJson);
    }

    // 重发场景使用，用于重新构建CorrelationData
    public static MqCorrelationData of(String messageId, String bizType, String bizKey, String traceId, String exchange, String routingKey, String bodyJson) {
        return new MqCorrelationData(messageId, bizType, bizKey, traceId, exchange, routingKey, true, bodyJson);
    }
}
