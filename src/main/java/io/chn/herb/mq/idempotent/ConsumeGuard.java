package io.chn.herb.mq.idempotent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ConsumeGuard {

    private final MqConsumeLogMapper mqConsumeLogMapper;

    // TODO redis实现快速判断 当前只适合并发度较低情况
    public boolean tryConsume(String messageId, String consumer) {
        if (messageId == null || consumer == null) {
            log.warn("消息缺少 messageId，跳过幂等校验 consumer={}", consumer);
            return true;
        }
        int inserted = mqConsumeLogMapper.insertIgnore(messageId, consumer);
        if (inserted == 0) {
            log.warn("【消费幂等】重复消息已丢弃 consumer={} messageId={}", consumer, messageId);
            return false;
        }
        return true;
    }

}
