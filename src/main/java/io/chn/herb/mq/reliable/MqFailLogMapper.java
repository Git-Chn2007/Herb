package io.chn.herb.mq.reliable;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface MqFailLogMapper extends BaseMapper<MqFailLogPo> {
    // 处理NACK && RETURN双重到达导致数据库插入重复报错
    @Insert("""
            INSERT INTO mq_fail_log
                (message_id, biz_type, exchange_name, routing_key, message_body, fail_reason,
                 status, retry_count, next_retry_time)
            VALUES
                (#{messageId}, #{bizType}, #{exchangeName}, #{routingKey}, #{messageBody}, #{failReason},
                 0, 0, #{nextRetryTime})
            ON DUPLICATE KEY UPDATE
                fail_reason = VALUES(fail_reason),
                update_time = NOW()
            """)
    int upsert(MqFailLogPo po);

    // 查询消息失败表的消息数据
    @Select(""" 
            select * from mq_fail_log
            where status = 0 and next_retry_time <= now()
            order by id
            LIMIT #{limit}
            """)
    List<MqFailLogPo> selectPending(@Param("limit") int limit);

    // 确认回调ack后吧兜底记录标记成功
    @Update("""
            UPDATE mq_fail_log set status = 1, update_time = now()
            WHERE message_id = #{messageId} and status = 0
            """)
    int markSuccess (@Param("messageId") String messageId);

    // 更新重试信息
    @Update("""
            UPDATE mq_fail_log
               SET retry_count = retry_count + 1,
                   next_retry_time = #{nextRetryTime},
                   update_time = NOW()
             WHERE id = #{id}
            """)
    int markRetried(@Param("id") Long id, @Param("nextRetryTime") LocalDateTime nextRetryTime);

    // 重试次数耗尽 标记失败
    @Update ("UPDATE mq_fail_log SET status = 2, update_time = NOW() WHERE id = #{id}")
    int markExhausted(@Param("id") Long id);


}
