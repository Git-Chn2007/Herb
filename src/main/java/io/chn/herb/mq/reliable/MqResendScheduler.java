package io.chn.herb.mq.reliable;

import io.chn.herb.common.props.HerbalProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

/*
* 发送失败补偿机制
* */

@Slf4j
@Component
@RequiredArgsConstructor
/*
* 如果 YAML 中 herb.mq.resend.enabled 的值为 true，或者压根没配置，
*       这个 Bean 就会生效；如果明确配了 false，直接无视该 Bean。
*/
@ConditionalOnProperty(name = "herb.mq.resend.enabled", havingValue = "true", matchIfMissing = true)
public class MqResendScheduler {
    private final MqFailLogMapper mqFailLogMapper;
    private final RabbitTemplate rabbitTemplate;
    private final HerbalProperties properties;

    // 定时重试任务
    @Scheduled(fixedDelayString = "${herb.mq.resend.interval-ms:30000", initialDelayString = "15000")
    public void resendFailedMessages() {
        List<MqFailLogPo> pending = mqFailLogMapper.selectPending(20);
        if (pending == null || pending.isEmpty()) {
            return;
        }
        log.info("【MQ 补偿】本轮待重发 {} 条", pending.size());
        // 遍历执行重试任务
        for (MqFailLogPo mqFailLogPo : pending) {
            resend(mqFailLogPo);
        }
    }

    // 重发逻辑
    private void resend(MqFailLogPo mqFailLogPo) {
        // 判断是否超出最大重试次数
        int maxRetryCount = properties.getMq().getResend().getMaxRetry();
        if (mqFailLogPo.getRetryCount() >= maxRetryCount) {
            mqFailLogMapper.markExhausted(mqFailLogPo.getId());
            // 生产环境这里应该接告警（钉钉/企微/邮件），人工介入
            log.error("【MQ 补偿】重试耗尽，需人工处理 messageId={} exchange={} rk={}",
                    mqFailLogPo.getMessageId(), mqFailLogPo.getExchangeName(), mqFailLogPo.getRoutingKey());
            return;
        }

        try {
            MessageProperties messageProperties = new MessageProperties();
            messageProperties.setMessageId(mqFailLogPo.getMessageId());
            messageProperties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
            messageProperties.setContentEncoding(StandardCharsets.UTF_8.name());
            // 持久化
            messageProperties.setDeliveryMode(MessageDeliveryMode.PERSISTENT);
            messageProperties.setHeader("x-biz-type", mqFailLogPo.getBizType());
            messageProperties.setHeader("x-biz-key", mqFailLogPo.getBizKey());
            messageProperties.setHeader("x-trace-id", mqFailLogPo.getTraceKey());
            messageProperties.setHeader("x-retry", mqFailLogPo.getRetryCount() + 1);

            Message message = new Message(mqFailLogPo.getMessageBody().getBytes(StandardCharsets.UTF_8), messageProperties);
            // 使用send方法 直接发送字节流 不进行序列化
            rabbitTemplate.send(mqFailLogPo.getExchangeName(), mqFailLogPo.getRoutingKey(), message);

            // 重发成功后的处理
            // 指数退避
            long backoff = 30L * (1L << Math.min(mqFailLogPo.getRetryCount(), 5));
            mqFailLogMapper.markRetried(mqFailLogPo.getId(), LocalDateTime.now().plusSeconds(backoff));
            log.info("【MQ 补偿】已重发 messageId={} 第 {} 次，下次不早于 {} 秒后",
                    mqFailLogPo.getMessageId(), mqFailLogPo.getRetryCount() + 1, backoff);

        } catch (Exception e) {
            // 重发失败后的处理
            log.error("【MQ 补偿】重发异常 messageId={}", mqFailLogPo.getMessageId(), e);
            long backoff = 30L * (1L << Math.min(mqFailLogPo.getRetryCount(), 5));
            mqFailLogMapper.markRetried(mqFailLogPo.getId(), LocalDateTime.now().plusSeconds(backoff));
        }
    }
}
