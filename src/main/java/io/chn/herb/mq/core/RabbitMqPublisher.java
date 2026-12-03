package io.chn.herb.mq.core;

import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.chn.herb.mq.reliable.MqFailLogPo;
import io.chn.herb.mq.reliable.MqFailLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonUtils;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/*
* RabbitMQ发布实现
* 发送前：补全messageId/traceId 序列化成JSON
* 发送中：设置消息属性（持久化、contentType、业务头）+携带CorrelationData
* 发送后：confirm/return回调 在MqConfirmCallback里统一处理
* */
@Slf4j
@Component
@RequiredArgsConstructor
public class RabbitMqPublisher implements MqPublisher{

    private final RabbitTemplate rabbitTemplate;
    private final MqFailLogService failLogService;

    private boolean doSend(String exchange, String routingKey, BaseMessage message) {
        String json = null;
        try {
            // 构建correlationData
            json = JSONUtil.toJsonStr(message);
            MqCorrelationData correlationData = MqCorrelationData.of(message, exchange, routingKey, json);

            // 发送消息
            rabbitTemplate.convertAndSend(exchange, routingKey, message, msg -> {
                MessageProperties properties = msg.getMessageProperties();
                properties.setMessageId(message.getMessageId());
                properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
                properties.setContentEncoding(StandardCharsets.UTF_8.name());
                // 持久化：交换机、队列、消息三者都持久化
                properties.setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                properties.setHeader("x-biz-type", message.getBizType());
                properties.setHeader("x-biz-key", message.getBizKey());
                properties.setHeader("x-trace_id", MDC.get("traceId"));
                return msg;
            }, correlationData);

            log.info("消息已发送 exchange={} rk={} messageId={} bizType={} bizKey={}",
                    exchange, routingKey, message.getMessageId(), message.getBizType(), message.getBizKey());
            return true;
        } catch (Exception e) {
            log.error("消息发送异常 exchange={} rk={} messageId={}", exchange, routingKey, message.getMessageId(), e);
            if (json != null) {
                MqFailLogPo po = new MqFailLogPo();
                po.setMessageId(message.getMessageId());
                po.setBizType(message.getBizType());
                po.setExchangeName(exchange);
                po.setRoutingKey(routingKey);
                po.setMessageBody(json);
                po.setFailReason("SEND_EXCEPTION: " + e.getClass().getSimpleName() + " - " + e.getMessage());
                failLogService.saveAsync(po);
            }
            return false;
        }
    }


    @Override
    public boolean publish(String exchange, String routingKey, BaseMessage message) {
        return doSend(exchange, routingKey, message);
    }

    @Override
    public boolean publishDelay(String exchange, String routingKey, BaseMessage message) {
        return doSend(exchange, routingKey, message);
    }




}
