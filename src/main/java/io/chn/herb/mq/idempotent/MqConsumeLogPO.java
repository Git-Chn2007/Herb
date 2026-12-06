package io.chn.herb.mq.idempotent;
/*
* 消费记录 幂等表
* */

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("mq_consume_log")
public class MqConsumeLogPO {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String messageId;

    private String consumer;

    private Integer status;

    private LocalDateTime createTime;
}
