package io.chn.herb.mq.dlq;

/*
* 死信落库
* */

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class DlqRecorder {

    private final MqDeadLetterMapper mqDeadLetterMapper;

    @SuppressWarnings("unchecked")
    public void record(String queueName, Message message) {
        try {
            Map<String, Object> headers = message.getMessageProperties().getHeaders();
            String originalExchange = null;
            String originalRoutingKey = null;
            String reason = null;

            // 获取原交换机名称 路由键 失败原因
            Object xDeath = headers.get("x-death");
            if(xDeath instanceof List<?> deaths && !deaths.isEmpty()) {
                // 可能有多条death记录
                Map<String, Object> first = (Map<String, Object>) deaths.get(0);
                originalExchange = String.valueOf(first.get("exchange"));
                // routingKey可能会有多个
                List<String> routingKeys = (List<String>)first.get("routing-keys");
                originalRoutingKey = routingKeys != null && !routingKeys.isEmpty()? routingKeys.get(0) : null;
                reason = String.valueOf(first.get("reason"));
            }

            // 提取消息头中的业务元数据
            String bizType = String.valueOf(headers.getOrDefault("x-biz-type", "UNKNOWN"));
            String bizKey = String.valueOf(headers.getOrDefault("x-biz-key", "UNKNOWN"));
            String traceId = String.valueOf(headers.getOrDefault("x-trace-id", "UNKNOWN"));

            // messageId兜底
            String messageId = message.getMessageProperties().getMessageId();
            if (messageId == null || messageId.isBlank()) {
                messageId = "unknown-" + System.nanoTime();
            }

            MqDeadLetterPO po = new MqDeadLetterPO();
            po.setMessageId(messageId);
            po.setExchangeName(originalExchange);
            po.setQueueName(queueName);
            po.setRoutingKey(originalRoutingKey != null ? originalRoutingKey : message.getMessageProperties().getReceivedRoutingKey());
            po.setBizType(bizType);
            po.setBizKey(bizKey);
            po.setTraceId(traceId);
            po.setMessageBody(new String(message.getBody(), StandardCharsets.UTF_8));
            po.setErrorMsg(reason);
            po.setReplayStatus(0);
            mqDeadLetterMapper.insert(po);

            log.error("【死信】queue={} messageId={} reason={} body={}",
                    queueName, po.getMessageId(), reason, abbreviate(po.getMessageBody()));
        } catch (Exception e) {
            // 记录死信本身失败时不能让消费者无限重投，打日志后放行
            log.error("死信落库失败 queue={}", queueName, e);
        }
    }

    // message截取
    private Object abbreviate(String messageBody) {
        if (messageBody == null) {
            return null;
        }
        return messageBody.length() <= 300 ? messageBody : messageBody.substring(0, 300) + "...";
    }
}
