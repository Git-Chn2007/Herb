package io.chn.herb.mq.core;

import org.slf4j.MDC;

/*
* 将traceId写入消费者MDC，方便日志追踪
* */
public final class MessageTrace {
    private MessageTrace() {}

    public static void restore(BaseMessage message) {
        if (message != null && message.getTraceId() != null) {
            MDC.put("traceId", message.getTraceId());
        }
    }

    public static void clear() {
        MDC.remove("traceId");
    }
}
