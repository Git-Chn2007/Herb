package io.chn.herb.mq.dlq;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("mq_dead_letter")
public class MqDeadLetterPO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String messageId;
    private String queueName;
    private String exchangeName;
    private String routingKey;
    private String bizType;
    private String bizKey;
    private String traceId;
    private String messageBody;
    private String errorMsg;
    /** 0 未处理 1 已重放 2 已丢弃 */
    private Integer replayStatus;
    private LocalDateTime createTime;
}
