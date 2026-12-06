package io.chn.herb.mq.reliable;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("mq_fail_log")
public class MqFailLogPo {
    @TableId(type = IdType.AUTO)
    private Long id;

    // 消息基础信息：信息id、交换机名称、路由键名称、业务类型、消息主体、失败原因
    private String messageId;
    private String bizType;
    private String bizKey;
    private String traceKey;
    private String exchangeName;
    private String routingKey;
    private String messageBody;
    private String failReason;
    // 信息状态
    private Integer status;
    private Integer retryCount;
    private LocalDateTime nextRetryTime;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
