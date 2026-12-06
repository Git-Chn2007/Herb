package io.chn.herb.mq.reliable;

import io.chn.herb.mq.core.MqCorrelationData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ReturnedMessage;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;


@Slf4j
@Component
@RequiredArgsConstructor
public class MqConfirmCallback implements RabbitTemplate.ConfirmCallback, RabbitTemplate.ReturnsCallback {
    private final MqFailLogService mqFailLogService;

    /*
    * 到达交换机的异步处理逻辑
    * */
    @Override
    public void confirm(CorrelationData correlationData, boolean ack, String cause) {

        String messageId = correlationData != null ? correlationData.getId() : null;
        // 判断correlationData是否存在
        if (!ack) {
            if (!(correlationData instanceof MqCorrelationData data)) {
                log.error("【MQ 告警】非自定义消息发送失败，且无回执信息 messageId={}, cause={}", messageId, cause);
            } else {
                log.error("【MQ 告警】消息未到达交换机 messageId={}, cause={}", messageId, cause);
                MqFailLogPo po = new MqFailLogPo();
                po.setMessageId(data.getMessageId());
                po.setBizType(data.getBizType());
                po.setBizKey(data.getBizKey());
                po.setTraceKey(data.getTraceId());
                po.setExchangeName(data.getExchange());
                po.setRoutingKey(data.getRoutingKey());
                po.setMessageBody(data.getBodyJson());
                po.setFailReason("CONFIRM_NACK: " + cause);
                mqFailLogService.saveAsync(po);
            }
            return;
        }

        // 判断受否发送失败
        log.debug("消息到达交换机 messageId={}", messageId);
    }

    /*
    * 路由失败处理逻辑
    * */
    @Override
    public void returnedMessage(ReturnedMessage returnedMessage) {
        String messageId = returnedMessage.getMessage().getMessageProperties().getMessageId();
        log.error("【MQ 告警】 消息路由失败 messageId={} exchange={} rk{} reply={}", messageId, returnedMessage.getExchange(), returnedMessage.getRoutingKey(), returnedMessage.getReplyText());

        MqFailLogPo po = new MqFailLogPo();
        // 为无messageId的设置id（以纳秒为后缀）
        po.setMessageId(messageId == null ? "unknown-" + System.nanoTime() : messageId);
        po.setBizType(String.valueOf(returnedMessage.getMessage().getMessageProperties()
                .getHeaders().getOrDefault("x-biz-type", "UNKNOWN")));
        po.setBizKey(String.valueOf(returnedMessage.getMessage().getMessageProperties()
                .getHeaders().getOrDefault("x-biz-key", "UNKNOWN")));
        po.setTraceKey(String.valueOf(returnedMessage.getMessage().getMessageProperties()
                .getHeaders().getOrDefault("x-trace-key", "UNKNOWN")));
        po.setExchangeName(returnedMessage.getExchange());
        po.setRoutingKey(returnedMessage.getRoutingKey());
        po.setMessageBody(new String (returnedMessage.getMessage().getBody(), StandardCharsets.UTF_8));
        po.setFailReason("RETURNED: " + returnedMessage.getReplyText());
        mqFailLogService.saveAsync(po);
    }
}
