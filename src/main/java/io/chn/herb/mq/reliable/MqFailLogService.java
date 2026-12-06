package io.chn.herb.mq.reliable;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/*
* 失败消息落库机制
* */
@Slf4j
@Component
@RequiredArgsConstructor
public class MqFailLogService {

    private final MqFailLogMapper mqFailLogMapper;

    @Async("taskExecutor")
    public void saveAsync(MqFailLogPo po) {
        try {
            po.setNextRetryTime(LocalDateTime.now().plusSeconds(30));
            mqFailLogMapper.upsert(po);
            log.warn("【MQ 兜底】消息发送失败已落库 messageId={} reason={}", po.getMessageId(), po.getFailReason());
        } catch (Exception e) {
            // 兜底失败 告警 不影响主线程
            log.error("【MQ 兜底】落库失败 messageId={}", po.getMessageId(), e);
        }
    }

    public void markSuccess(String messageId) {
        try {
            mqFailLogMapper.markSuccess(messageId);
        } catch (Exception e) {
            log.warn("标记消息成功失败 messageId={}", messageId, e);
        }

    }
}
