package io.chn.herb.mq.core;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.slf4j.MDC;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public abstract class BaseMessage {
    private String messageId;
    private String bizType;
    private String bizKey;
    private String traceId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    // 业务发生时间，不是消息发送时间
    private LocalDateTime occurredAt;

    private int version = 1;

    /*
    * 发送前补全元数据，这里抽取了公共逻辑
    * */
    public void prepare(MqBizType type, String bizKey) {
        this.messageId = UUID.randomUUID().toString().replace("-", "");
        this.bizType = type.name();
        this.bizKey = bizKey;
        this.traceId = MDC.get("traceId");
        this.occurredAt = LocalDateTime.now();
    }
}
